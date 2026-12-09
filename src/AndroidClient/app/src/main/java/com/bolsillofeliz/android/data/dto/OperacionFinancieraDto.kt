package com.bolsillofeliz.android.data.dto

import java.math.BigDecimal

data class OperacionFinancieraDto(
    val idEntidad: Int,
    val idCuenta: Int? = null,
    val registrarDesembolso: Boolean = false,
    val nombre: String,
    val montoOriginal: BigDecimal,
    val fecha: String,
    val fechaVencimiento: String? = null,
    val cuotaMensual: BigDecimal? = null,
    val estado: String,
    val descripcion: String? = null
)