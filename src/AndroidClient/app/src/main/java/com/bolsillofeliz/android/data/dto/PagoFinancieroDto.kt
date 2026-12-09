package com.bolsillofeliz.android.data.dto

import java.math.BigDecimal

data class PagoFinancieroDto(
    val idFinanciamiento: Int,
    val idCuenta: Int,
    val monto: BigDecimal,
    val fecha: String,
    val descripcion: String? = null
)