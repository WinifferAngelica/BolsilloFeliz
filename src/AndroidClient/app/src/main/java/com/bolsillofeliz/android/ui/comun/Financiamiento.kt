package com.bolsillofeliz.android.ui.comun

import java.math.BigDecimal

data class Financiamiento(
    val id: Int = 0,
    val idEntidad: Int = 0,
    val idTransaccionDesembolso: Int? = null,
    val nombre: String = "",
    val montoOriginal: BigDecimal = BigDecimal.ZERO,
    val fecha: String = "",
    val fechaVencimiento: String? = null,
    val cuotaMensual: BigDecimal? = null,
    val estado: String = "",
    val descripcion: String? = null,
    val idCuenta: Int? = null,
    val registrarDesembolso: Boolean = false
)

data class PagoFinanciamiento(
    val id: Int = 0,
    val idFinanciamiento: Int = 0,
    val idTransaccion: Int = 0,
    val monto: BigDecimal = BigDecimal.ZERO,
    val fecha: String = "",
    val descripcion: String? = null,
    val idCuenta: Int = 0
)