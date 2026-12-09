package com.bolsillofeliz.android.ui.comun

import com.bolsillofeliz.android.data.dto.*
import com.bolsillofeliz.android.data.repository.FinanciamientoRepository
import com.bolsillofeliz.android.utils.*
import java.math.BigDecimal

class PagosFinanciamientoActivity :
    ListadoActivity<PagoFinanciamiento>() {

    private val esDeuda: Boolean
        get() = intent.getBooleanExtra(
            "esDeuda",
            true
        )

    private val idFinanciamiento: Int
        get() = intent.getIntExtra(
            "idFinanciamiento",
            0
        )

    private val repository by lazy {
        FinanciamientoRepository(esDeuda)
    }

    private var financiamiento:
            Financiamiento? = null

    private var todosPagos =
        emptyList<PagoFinanciamiento>()

    private var transacciones =
        emptyList<TransaccionDto>()

    private var cuentas =
        emptyList<CuentaDto>()

    private var monedas =
        emptyList<MonedaDto>()

    override val titulo: String
        get() = if (esDeuda) {
            "Pagos de deuda"
        } else {
            "Abonos de préstamo"
        }

    override val subtitulo =
        "Historial de movimientos asociados."

    override val textoNuevo: String
        get() = if (esDeuda) {
            "+ Registrar pago"
        } else {
            "+ Registrar abono"
        }

    override suspend fun consultar():
            List<PagoFinanciamiento> {

        financiamiento =
            repository.obtenerRegistros().find {
                it.id == idFinanciamiento
            }

        todosPagos = repository.obtenerPagos()

        transacciones =
            repository.obtenerTransacciones()

        cuentas = repository.obtenerCuentas()

        monedas = repository.obtenerMonedas()

        binding.txtSubtitulo.text =
            financiamiento?.nombre.orEmpty()

        return todosPagos.filter {

            it.idFinanciamiento ==
                    idFinanciamiento
        }
    }

    override suspend fun guardar(
        registro: PagoFinanciamiento
    ) {

        repository.guardarPago(registro)
    }

    override suspend fun eliminar(
        registro: PagoFinanciamiento
    ) {

        repository.eliminarPago(registro.id)
    }

    override fun representar(
        registro: PagoFinanciamiento
    ): RegistroVisual {

        val transaccion = transacciones.find {
            it.idTransaccion == registro.idTransaccion
        }

        val cuenta = cuentas.find {
            it.idCuenta == transaccion?.idCuenta
        }

        val moneda = monedas.find {
            it.idMoneda == cuenta?.idMoneda
        }

        return RegistroVisual(
            titulo =
                if (esDeuda) "Pago de deuda"
                else "Abono recibido",
            subtitulo =
                FechaHelper.formatear(registro.fecha),
            valor = FormatoMoneda.formatear(
                registro.monto,
                moneda?.simbolo.orEmpty()
            ),
            detalle = listOfNotNull(
                cuenta?.let {
                    "Cuenta: ${it.nombre}"
                },
                "Transacción #${registro.idTransaccion}",
                registro.descripcion
            ).joinToString("\n"),
            permiteAcciones = false
        )
    }

    override fun mostrarFormulario(
        registro: PagoFinanciamiento?
    ) {

        if (registro != null) return

        val actual = financiamiento ?: return

        val estadosPermitidos = if (esDeuda) {

            listOf("Activa", "Vencida")

        } else {

            listOf("Activo", "Vencido")
        }

        if (actual.estado !in estadosPermitidos) {

            mostrarError(
                IllegalStateException(
                    "El estado actual no permite registrar movimientos."
                )
            )

            return
        }

        val pagado = todosPagos.filter {

            it.idFinanciamiento == idFinanciamiento

        }.sumOf { it.monto }

        val pendiente =
            CalculosFinancieros.pendiente(
                actual.montoOriginal,
                pagado
            )

        if (pendiente <= BigDecimal.ZERO) {

            mostrarError(
                IllegalStateException(
                    "No existe un monto pendiente."
                )
            )

            return
        }

        val desembolso = transacciones.find {

            it.idTransaccion ==
                    actual.idTransaccionDesembolso
        }

        val cuentaDesembolso = cuentas.find {

            it.idCuenta == desembolso?.idCuenta
        }

        val cuentasDisponibles =
            if (cuentaDesembolso != null) {

                cuentas.filter {

                    it.idMoneda ==
                            cuentaDesembolso.idMoneda
                }

            } else {

                cuentas
            }

        if (cuentasDisponibles.isEmpty()) {

            mostrarError(
                IllegalStateException(
                    "No hay cuentas disponibles para esta operación."
                )
            )

            return
        }

        val formulario = FormularioHelper(this)

        val opciones = cuentasDisponibles.map { cuenta ->

            val moneda = monedas.find {
                it.idMoneda == cuenta.idMoneda
            }

            Opcion(
                cuenta.idCuenta,
                "${cuenta.nombre} - ${
                    moneda?.codigo.orEmpty()
                }"
            )
        }

        val cuenta = formulario.selector(
            if (esDeuda) {
                "Cuenta desde donde realizarás el pago"
            } else {
                "Cuenta donde recibirás el abono"
            },
            opciones
        )

        val monto = formulario.campoMonto(
            if (esDeuda) {
                "Monto del pago"
            } else {
                "Monto del abono"
            },
            null
        )

        val fecha = formulario.fecha(
            FechaHelper.hoy()
        )

        val descripcion = formulario.campo(
            "Descripción"
        )

        abrirFormulario(
            if (esDeuda) {
                "Registrar pago"
            } else {
                "Registrar abono"
            },
            formulario
        ) {

            val montoValor =
                Validaciones.monto(monto.valor())

            require(montoValor <= pendiente) {

                "El monto supera lo pendiente: ${
                    FormatoMoneda.formatear(pendiente)
                }"
            }

            require(
                fecha() >= actual.fecha.take(10)
            ) {

                "La fecha no puede ser anterior al financiamiento."
            }

            PagoFinanciamiento(
                idFinanciamiento = idFinanciamiento,
                idCuenta = requireNotNull(
                    cuenta.idSeleccionado()
                ) {
                    "Selecciona una cuenta."
                },
                monto = montoValor,
                fecha = fecha(),
                descripcion =
                    descripcion.valorOpcional()
            )
        }
    }
}