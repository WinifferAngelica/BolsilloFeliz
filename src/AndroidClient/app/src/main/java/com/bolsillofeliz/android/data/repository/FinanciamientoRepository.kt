package com.bolsillofeliz.android.data.repository

import com.bolsillofeliz.android.data.dto.*
import com.bolsillofeliz.android.data.remote.ApiClient
import com.bolsillofeliz.android.ui.comun.*
import com.bolsillofeliz.android.utils.RespuestaApi

class FinanciamientoRepository(
    private val esDeuda: Boolean
) {

    private val api = ApiClient.api

    private val deudas = DeudasRepository()

    private val prestamos = PrestamosRepository()

    suspend fun obtenerRegistros():
            List<Financiamiento> {

        return if (esDeuda) {

            deudas.obtenerDeudas().map {

                Financiamiento(
                    id = it.idDeuda,
                    idEntidad = it.idEntidad,
                    idTransaccionDesembolso =
                        it.idTransaccionDesembolso,
                    nombre = it.nombre,
                    montoOriginal = it.montoOriginal,
                    fecha = it.fechaDeuda,
                    fechaVencimiento = it.fechaVencimiento,
                    cuotaMensual = it.cuotaMensual,
                    estado = it.estado,
                    descripcion = it.descripcion
                )
            }

        } else {

            prestamos.obtenerPrestamos().map {

                Financiamiento(
                    id = it.idPrestamo,
                    idEntidad = it.idEntidad,
                    idTransaccionDesembolso =
                        it.idTransaccionDesembolso,
                    nombre = it.nombre,
                    montoOriginal = it.montoOriginal,
                    fecha = it.fechaPrestamo,
                    fechaVencimiento = it.fechaVencimiento,
                    cuotaMensual = it.cuotaMensual,
                    estado = it.estado,
                    descripcion = it.descripcion
                )
            }
        }
    }

    suspend fun obtenerEntidades() =
        deudas.obtenerEntidades()

    suspend fun obtenerCuentas() =
        deudas.obtenerCuentas()

    suspend fun obtenerMonedas() =
        deudas.obtenerMonedas()

    suspend fun obtenerTransacciones() =
        deudas.obtenerTransacciones()

    suspend fun obtenerPagos():
            List<PagoFinanciamiento> {

        return if (esDeuda) {

            deudas.obtenerDetalles().map {

                PagoFinanciamiento(
                    id = it.idDetalleDeuda,
                    idFinanciamiento = it.idDeuda,
                    idTransaccion = it.idTransaccion,
                    monto = it.montoPagado,
                    fecha = it.fechaPago,
                    descripcion = it.descripcion
                )
            }

        } else {

            prestamos.obtenerDetalles().map {

                PagoFinanciamiento(
                    id = it.idDetallePrestamo,
                    idFinanciamiento = it.idPrestamo,
                    idTransaccion = it.idTransaccion,
                    monto = it.montoPagado,
                    fecha = it.fechaPago,
                    descripcion = it.descripcion
                )
            }
        }
    }

    suspend fun guardar(
        registro: Financiamiento
    ) {

        if (registro.id == 0) {

            crearFinanciamiento(registro)

            return
        }

        val original = requireNotNull(
            obtenerRegistros().find {
                it.id == registro.id
            }
        ) {
            "El registro no está disponible."
        }

        // Evita modificar datos financieros que ya
        // tienen una transacción asociada.

        if (original.idTransaccionDesembolso != null) {

            require(
                registro.montoOriginal.compareTo(
                    original.montoOriginal
                ) == 0 &&
                        registro.fecha == original.fecha
            ) {
                "No puedes modificar el monto o la fecha de un desembolso registrado."
            }
        }

        if (esDeuda) {

            deudas.guardarDeuda(
                DeudaDto(
                    idDeuda = registro.id,
                    idEntidad = registro.idEntidad,
                    idTransaccionDesembolso =
                        original.idTransaccionDesembolso,
                    nombre = registro.nombre,
                    montoOriginal = registro.montoOriginal,
                    fechaDeuda = registro.fecha,
                    fechaVencimiento = registro.fechaVencimiento,
                    cuotaMensual = registro.cuotaMensual,
                    estado = registro.estado,
                    descripcion = registro.descripcion
                )
            )

        } else {

            prestamos.guardarPrestamo(
                PrestamoDto(
                    idPrestamo = registro.id,
                    idEntidad = registro.idEntidad,
                    idTransaccionDesembolso =
                        original.idTransaccionDesembolso,
                    nombre = registro.nombre,
                    montoOriginal = registro.montoOriginal,
                    fechaPrestamo = registro.fecha,
                    fechaVencimiento = registro.fechaVencimiento,
                    cuotaMensual = registro.cuotaMensual,
                    estado = registro.estado,
                    descripcion = registro.descripcion
                )
            )
        }
    }

    private suspend fun crearFinanciamiento(
        registro: Financiamiento
    ) {

        val dto = OperacionFinancieraDto(
            idEntidad = registro.idEntidad,
            idCuenta = registro.idCuenta,
            registrarDesembolso =
                registro.registrarDesembolso,
            nombre = registro.nombre,
            montoOriginal = registro.montoOriginal,
            fecha = registro.fecha.take(10),
            fechaVencimiento =
                registro.fechaVencimiento?.take(10),
            cuotaMensual = registro.cuotaMensual,
            estado = registro.estado,
            descripcion = registro.descripcion
        )

        val respuesta = if (esDeuda) {

            api.crearDeudaConDesembolso(dto)

        } else {

            api.crearPrestamoConDesembolso(dto)
        }

        RespuestaApi.verificar(respuesta)
    }

    suspend fun eliminar(id: Int) {

        val registro = requireNotNull(
            obtenerRegistros().find {
                it.id == id
            }
        ) {
            "El registro no está disponible."
        }

        require(
            registro.idTransaccionDesembolso == null
        ) {
            "No puedes eliminar un registro con desembolso asociado."
        }

        require(
            obtenerPagos().none {
                it.idFinanciamiento == id
            }
        ) {
            "No puedes eliminar un registro que contiene pagos o abonos."
        }

        if (esDeuda) {

            deudas.eliminarDeuda(id)

        } else {

            prestamos.eliminarPrestamo(id)
        }
    }

    suspend fun guardarPago(
        pago: PagoFinanciamiento
    ) {

        require(pago.id == 0) {
            "No se permite modificar un pago registrado."
        }

        require(pago.idCuenta > 0) {
            "Selecciona una cuenta."
        }

        val dto = PagoFinancieroDto(
            idFinanciamiento = pago.idFinanciamiento,
            idCuenta = pago.idCuenta,
            monto = pago.monto,
            fecha = pago.fecha.take(10),
            descripcion = pago.descripcion
        )

        val respuesta = if (esDeuda) {

            api.registrarPagoFinanciero(dto)

        } else {

            api.registrarAbonoFinanciero(dto)
        }

        RespuestaApi.verificar(respuesta)
    }

    suspend fun eliminarPago(id: Int) {

        throw IllegalStateException(
            "No se puede eliminar un pago con una transacción asociada."
        )
    }
}