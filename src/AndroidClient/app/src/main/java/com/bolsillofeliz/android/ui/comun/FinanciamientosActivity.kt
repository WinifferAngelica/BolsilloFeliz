package com.bolsillofeliz.android.ui.comun

import android.content.Intent
import com.bolsillofeliz.android.R
import com.bolsillofeliz.android.data.dto.*
import com.bolsillofeliz.android.data.repository.FinanciamientoRepository
import com.bolsillofeliz.android.utils.*

abstract class FinanciamientosActivity :
    ListadoActivity<Financiamiento>() {

    protected abstract val esDeuda: Boolean

    private val repository by lazy {
        FinanciamientoRepository(esDeuda)
    }

    private var entidades =
        emptyList<EntidadDto>()

    private var cuentas =
        emptyList<CuentaDto>()

    private var monedas =
        emptyList<MonedaDto>()

    private var pagos =
        emptyList<PagoFinanciamiento>()

    override val titulo: String
        get() = if (esDeuda) {
            "Deudas"
        } else {
            "Préstamos"
        }

    override val subtitulo: String
        get() = if (esDeuda) {
            "Controla tus deudas y pagos."
        } else {
            "Controla tus préstamos y abonos."
        }

    override val textoNuevo: String
        get() = if (esDeuda) {
            "+ Nueva deuda"
        } else {
            "+ Nuevo préstamo"
        }

    override suspend fun consultar():
            List<Financiamiento> {

        entidades = repository.obtenerEntidades()

        cuentas = repository.obtenerCuentas()

        monedas = repository.obtenerMonedas()

        pagos = repository.obtenerPagos()

        return repository.obtenerRegistros()
    }

    override fun onResume() {

        super.onResume()

        if (!isFinishing) {
            cargar()
        }
    }

    override suspend fun guardar(
        registro: Financiamiento
    ) {

        repository.guardar(registro)
    }

    override suspend fun eliminar(
        registro: Financiamiento
    ) {

        repository.eliminar(registro.id)
    }

    override fun representar(
        registro: Financiamiento
    ): RegistroVisual {

        val entidad = entidades.find {
            it.idEntidad == registro.idEntidad
        }

        val pagosRegistro = pagos.filter {
            it.idFinanciamiento == registro.id
        }

        val pagado = pagosRegistro.sumOf {
            it.monto
        }

        val pendiente =
            CalculosFinancieros.pendiente(
                registro.montoOriginal,
                pagado
            )

        val detalle = buildString {

            appendLine(
                "Entidad: ${entidad?.nombre ?: "No disponible"}"
            )

            appendLine(
                "Monto original: ${
                    FormatoMoneda.formatear(
                        registro.montoOriginal
                    )
                }"
            )

            appendLine(
                "Pagado: ${
                    FormatoMoneda.formatear(pagado)
                }"
            )

            appendLine(
                "Progreso: ${
                    CalculosFinancieros.formatearPorcentaje(
                        pagado,
                        registro.montoOriginal
                    )
                }"
            )

            appendLine(
                if (
                    registro.idTransaccionDesembolso != null
                ) {
                    "Desembolso registrado"
                } else {
                    "Sin desembolso asociado"
                }
            )

            registro.fechaVencimiento?.let {

                appendLine(
                    "Vencimiento: ${
                        FechaHelper.formatear(it)
                    }"
                )
            }

            append(registro.descripcion.orEmpty())
        }

        return RegistroVisual(
            titulo = registro.nombre,
            subtitulo = registro.estado,
            valor = "Pendiente: ${
                FormatoMoneda.formatear(pendiente)
            }",
            detalle = detalle,
            colorValor =
                if (esDeuda) R.color.bf_error
                else R.color.bf_green_dark,
            progreso =
                CalculosFinancieros.progreso(
                    pagado,
                    registro.montoOriginal
                ),
            permiteEliminar =
                registro.idTransaccionDesembolso == null &&
                        pagosRegistro.isEmpty(),
            textoAccion =
                if (esDeuda) "Gestionar pagos"
                else "Gestionar abonos",
            accion = {

                if (!ocupado) {

                    startActivity(
                        Intent(
                            this,
                            PagosFinanciamientoActivity::class.java
                        )
                            .putExtra("esDeuda", esDeuda)
                            .putExtra(
                                "idFinanciamiento",
                                registro.id
                            )
                    )
                }
            }
        )
    }

    override fun mostrarFormulario(
        registro: Financiamiento?
    ) {

        if (entidades.isEmpty()) {

            mostrarError(
                IllegalStateException(
                    "Primero registra una entidad."
                )
            )

            return
        }

        val formulario = FormularioHelper(this)

        val nombre = formulario.campo(
            "Nombre",
            registro?.nombre.orEmpty(),
            maximo = 120
        )

        val opciones = entidades.map {
            Opcion(it.idEntidad, it.nombre)
        }

        val entidad = formulario.selector(
            "Entidad",
            opciones,
            opciones.find {
                it.valor == registro?.idEntidad
            }
        )

        val monto = formulario.campoMonto(
            "Monto original",
            registro?.montoOriginal
        )

        val fecha = formulario.fecha(
            registro?.fecha ?: FechaHelper.hoy()
        )

        val vencimiento = formulario.fechaOpcional(
            "Fecha de vencimiento",
            registro?.fechaVencimiento
        )

        val cuota = formulario.campoMonto(
            "Cuota mensual (opcional)",
            registro?.cuotaMensual
        )

        val estados = if (esDeuda) {

            listOf(
                "Activa",
                "Pagada",
                "Vencida",
                "Cancelada"
            )

        } else {

            listOf(
                "Activo",
                "Pagado",
                "Vencido",
                "Cancelado"
            )
        }

        val estado = formulario.selector(
            "Estado",
            estados,
            registro?.estado ?: estados.first()
        )

        val opcionesCuentas =
            listOf(
                Opcion(0, "Sin desembolso")
            ) + cuentas.map { cuenta ->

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

        val cuentaDesembolso =
            if (registro == null) {

                formulario.selector(
                    if (esDeuda) {
                        "Cuenta donde recibiste el dinero"
                    } else {
                        "Cuenta desde donde prestaste el dinero"
                    },
                    opcionesCuentas,
                    opcionesCuentas.first()
                )

            } else {

                null
            }

        val descripcion = formulario.campo(
            "Descripción",
            registro?.descripcion.orEmpty()
        )

        abrirFormulario(
            if (registro == null) {

                if (esDeuda) {
                    "Nueva deuda"
                } else {
                    "Nuevo préstamo"
                }

            } else {

                "Editar registro"
            },
            formulario
        ) {

            val montoValor =
                Validaciones.monto(monto.valor())

            val pagado = pagos.filter {

                it.idFinanciamiento == registro?.id

            }.sumOf { it.monto }

            require(montoValor >= pagado) {

                "El monto original no puede ser menor que lo pagado."
            }

            Validaciones.validarFechas(
                fecha(),
                vencimiento()
            )

            val idCuenta =
                cuentaDesembolso
                    ?.idSeleccionado()
                    ?.takeIf { it > 0 }

            val estadoSeleccionado =
                estado.selectedItem.toString()

            if (idCuenta != null) {

                require(
                    estadoSeleccionado == estados.first()
                ) {

                    "Para registrar un desembolso, selecciona el estado ${estados.first()}."
                }
            }

            Financiamiento(
                id = registro?.id ?: 0,
                idEntidad = requireNotNull(
                    entidad.idSeleccionado()
                ) {
                    "Selecciona una entidad."
                },
                idTransaccionDesembolso =
                    registro?.idTransaccionDesembolso,
                nombre =
                    Validaciones.textoObligatorio(
                        nombre.valor(),
                        "Introduce el nombre."
                    ),
                montoOriginal = montoValor,
                fecha = fecha(),
                fechaVencimiento = vencimiento(),
                cuotaMensual =
                    Validaciones.montoOpcional(
                        cuota.valor()
                    ),
                estado = estadoSeleccionado,
                descripcion = descripcion.valorOpcional(),
                idCuenta = idCuenta,
                registrarDesembolso = idCuenta != null
            )
        }
    }
}