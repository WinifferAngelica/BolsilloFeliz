package com.bolsillofeliz.android.data.remote

import com.bolsillofeliz.android.data.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // =====================================
    // USUARIOS
    // =====================================

    @POST("api/Usuarios/login")
    suspend fun iniciarSesion(
        @Body login: LoginDto
    ): Response<LoginRespuestaDto>

    @POST("api/Usuarios")
    suspend fun registrarUsuario(
        @Body usuario: UsuarioDto
    ): Response<UsuarioDto>

    @GET("api/Usuarios")
    suspend fun obtenerUsuarios():
            Response<List<UsuarioDto>>

    @GET("api/Usuarios/{id}")
    suspend fun obtenerUsuario(
        @Path("id") id: Int
    ): Response<UsuarioDto>

    @PUT("api/Usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Int,
        @Body usuario: UsuarioDto
    ): Response<UsuarioDto>

    @PUT("api/Usuarios/{id}/password")
    suspend fun cambiarPassword(
        @Path("id") id: Int,
        @Body password: CambiarPasswordDto
    ): Response<Unit>

    @DELETE("api/Usuarios/{id}")
    suspend fun desactivarUsuario(
        @Path("id") id: Int
    ): Response<Unit>

    // =====================================
    // DASHBOARD
    // =====================================

    @GET("api/Dashboard")
    suspend fun obtenerDashboard(
        @Query("semanas") semanas: Int = 8
    ): Response<DashboardDto>

    // =====================================
// CUENTAS
// =====================================

    @GET("api/Cuentas")
    suspend fun obtenerCuentas():
            Response<List<CuentaDto>>

    @GET("api/Cuentas/{id}")
    suspend fun obtenerCuenta(
        @Path("id") id: Int
    ): Response<CuentaDto>

    @POST("api/Cuentas")
    suspend fun registrarCuenta(
        @Body cuenta: CuentaDto
    ): Response<Unit>

    @PUT("api/Cuentas/{id}")
    suspend fun actualizarCuenta(
        @Path("id") id: Int,
        @Body cuenta: CuentaDto
    ): Response<Unit>

    @DELETE("api/Cuentas/{id}")
    suspend fun eliminarCuenta(
        @Path("id") id: Int
    ): Response<Unit>

// =====================================
// MONEDAS
// =====================================

    @GET("api/Monedas")
    suspend fun obtenerMonedas():
            Response<List<MonedaDto>>

    // =====================================
// CATEGORIAS
// =====================================

    @GET("api/Categorias")
    suspend fun obtenerCategorias():
            Response<List<CategoriaDto>>

    @GET("api/Categorias/{id}")
    suspend fun obtenerCategoria(
        @Path("id") id: Int
    ): Response<CategoriaDto>

    @POST("api/Categorias")
    suspend fun registrarCategoria(
        @Body categoria: CategoriaDto
    ): Response<Unit>

    @PUT("api/Categorias/{id}")
    suspend fun actualizarCategoria(
        @Path("id") id: Int,
        @Body categoria: CategoriaDto
    ): Response<Unit>

    @DELETE("api/Categorias/{id}")
    suspend fun eliminarCategoria(
        @Path("id") id: Int
    ): Response<Unit>

    // =====================================
// ENTIDADES
// =====================================

    @GET("api/Entidades")
    suspend fun obtenerEntidades():
            Response<List<EntidadDto>>

    @GET("api/Entidades/{id}")
    suspend fun obtenerEntidad(
        @Path("id") id: Int
    ): Response<EntidadDto>

    @POST("api/Entidades")
    suspend fun registrarEntidad(
        @Body entidad: EntidadDto
    ): Response<Unit>

    @PUT("api/Entidades/{id}")
    suspend fun actualizarEntidad(
        @Path("id") id: Int,
        @Body entidad: EntidadDto
    ): Response<Unit>

    @DELETE("api/Entidades/{id}")
    suspend fun eliminarEntidad(
        @Path("id") id: Int
    ): Response<Unit>

// =====================================
// TRANSACCIONES
// =====================================

    @GET("api/Transacciones")
    suspend fun obtenerTransacciones(
        @Query("idCuenta") idCuenta: Int? = null,
        @Query("idCategoria") idCategoria: Int? = null
    ): Response<List<TransaccionDto>>

    @GET("api/Transacciones/{id}")
    suspend fun obtenerTransaccion(
        @Path("id") id: Int
    ): Response<TransaccionDto>

    @POST("api/Transacciones")
    suspend fun registrarTransaccion(
        @Body transaccion: TransaccionDto
    ): Response<Unit>

    @PUT("api/Transacciones/{id}")
    suspend fun actualizarTransaccion(
        @Path("id") id: Int,
        @Body transaccion: TransaccionDto
    ): Response<Unit>

    @DELETE("api/Transacciones/{id}")
    suspend fun eliminarTransaccion(
        @Path("id") id: Int
    ): Response<Unit>

// =====================================
// TRANSFERENCIAS
// =====================================

    @GET("api/Transferencias/detalle")
    suspend fun obtenerTransferencias():
            Response<List<TransferenciaCompletaDto>>

    @POST("api/Transferencias/detalle")
    suspend fun registrarTransferencia(
        @Body transferencia: TransferenciaCompletaDto
    ): Response<Unit>

    @PUT("api/Transferencias/detalle/{id}")
    suspend fun actualizarTransferencia(
        @Path("id") id: Int,
        @Body transferencia: TransferenciaCompletaDto
    ): Response<Unit>

    @DELETE("api/Transferencias/detalle/{id}")
    suspend fun eliminarTransferencia(
        @Path("id") id: Int
    ): Response<Unit>


 // ================================
// PRESUPUESTOS
// ================================

@GET("api/Presupuestos")
suspend fun obtenerPresupuestos():
    Response<List<PresupuestoDto>>

@GET("api/Presupuestos/{id}")
suspend fun obtenerPresupuesto(
    @Path("id") id: Int
): Response<PresupuestoDto>

@POST("api/Presupuestos")
suspend fun registrarPresupuesto(
    @Body presupuesto: PresupuestoDto
): Response<Unit>

@PUT("api/Presupuestos/{id}")
suspend fun actualizarPresupuesto(
    @Path("id") id: Int,
    @Body presupuesto: PresupuestoDto
): Response<Unit>

@DELETE("api/Presupuestos/{id}")
suspend fun eliminarPresupuesto(
    @Path("id") id: Int
): Response<Unit>

// ================================
// METAS DE AHORRO
// ================================

@GET("api/MetasAhorros")
suspend fun obtenerMetasAhorro():
    Response<List<MetaAhorroDto>>

@GET("api/MetasAhorros/{id}")
suspend fun obtenerMetaAhorro(
    @Path("id") id: Int
): Response<MetaAhorroDto>

@POST("api/MetasAhorros")
suspend fun registrarMetaAhorro(
    @Body meta: MetaAhorroDto
): Response<Unit>

@PUT("api/MetasAhorros/{id}")
suspend fun actualizarMetaAhorro(
    @Path("id") id: Int,
    @Body meta: MetaAhorroDto
): Response<Unit>

@DELETE("api/MetasAhorros/{id}")
suspend fun eliminarMetaAhorro(
    @Path("id") id: Int
): Response<Unit>

// ================================
// APORTES DE AHORRO
// ================================

@GET("api/AportesAhorros")
suspend fun obtenerAportesAhorro():
    Response<List<AporteAhorroDto>>

@GET("api/AportesAhorros/{id}")
suspend fun obtenerAporteAhorro(
    @Path("id") id: Int
): Response<AporteAhorroDto>

@POST("api/AportesAhorros")
suspend fun registrarAporteAhorro(
    @Body aporte: AporteAhorroDto
): Response<Unit>

@PUT("api/AportesAhorros/{id}")
suspend fun actualizarAporteAhorro(
    @Path("id") id: Int,
    @Body aporte: AporteAhorroDto
): Response<Unit>

@DELETE("api/AportesAhorros/{id}")
suspend fun eliminarAporteAhorro(
    @Path("id") id: Int
): Response<Unit>

// ================================
// DEUDAS
// ================================

@GET("api/Deudas")
suspend fun obtenerDeudas():
    Response<List<DeudaDto>>

@GET("api/Deudas/{id}")
suspend fun obtenerDeuda(
    @Path("id") id: Int
): Response<DeudaDto>

@POST("api/Deudas")
suspend fun registrarDeuda(
    @Body deuda: DeudaDto
): Response<Unit>

@PUT("api/Deudas/{id}")
suspend fun actualizarDeuda(
    @Path("id") id: Int,
    @Body deuda: DeudaDto
): Response<Unit>

@DELETE("api/Deudas/{id}")
suspend fun eliminarDeuda(
    @Path("id") id: Int
): Response<Unit>

// ================================
// DETALLES DE DEUDAS
// ================================

@GET("api/DetallesDeuda")
suspend fun obtenerDetallesDeudas():
    Response<List<DetallesDeudaDto>>

@GET("api/DetallesDeuda/{id}")
suspend fun obtenerDetalleDeuda(
    @Path("id") id: Int
): Response<DetallesDeudaDto>

@POST("api/DetallesDeuda")
suspend fun registrarDetalleDeuda(
    @Body detalle: DetallesDeudaDto
): Response<Unit>

@PUT("api/DetallesDeuda/{id}")
suspend fun actualizarDetalleDeuda(
    @Path("id") id: Int,
    @Body detalle: DetallesDeudaDto
): Response<Unit>

@DELETE("api/DetallesDeuda/{id}")
suspend fun eliminarDetalleDeuda(
    @Path("id") id: Int
): Response<Unit>

// ================================
// PRESTAMOS
// ================================

@GET("api/Prestamos")
suspend fun obtenerPrestamos():
    Response<List<PrestamoDto>>

@GET("api/Prestamos/{id}")
suspend fun obtenerPrestamo(
    @Path("id") id: Int
): Response<PrestamoDto>

@POST("api/Prestamos")
suspend fun registrarPrestamo(
    @Body prestamo: PrestamoDto
): Response<Unit>

@PUT("api/Prestamos/{id}")
suspend fun actualizarPrestamo(
    @Path("id") id: Int,
    @Body prestamo: PrestamoDto
): Response<Unit>

@DELETE("api/Prestamos/{id}")
suspend fun eliminarPrestamo(
    @Path("id") id: Int
): Response<Unit>

// ================================
// DETALLES DE PRESTAMOS
// ================================

@GET("api/DetallesPrestamo")
suspend fun obtenerDetallesPrestamos():
    Response<List<DetallesPrestamoDto>>

@GET("api/DetallesPrestamo/{id}")
suspend fun obtenerDetallePrestamo(
    @Path("id") id: Int
): Response<DetallesPrestamoDto>

@POST("api/DetallesPrestamo")
suspend fun registrarDetallePrestamo(
    @Body detalle: DetallesPrestamoDto
): Response<Unit>

@PUT("api/DetallesPrestamo/{id}")
suspend fun actualizarDetallePrestamo(
    @Path("id") id: Int,
    @Body detalle: DetallesPrestamoDto
): Response<Unit>

@DELETE("api/DetallesPrestamo/{id}")
suspend fun eliminarDetallePrestamo(
    @Path("id") id: Int
): Response<Unit>

// ================================
// NOTIFICACIONES
// ================================

    @GET("api/Notificaciones")
    suspend fun obtenerNotificaciones():
            Response<List<NotificacionDto>>

    @GET("api/Notificaciones/{id}")
    suspend fun obtenerNotificacion(
        @Path("id") id: Int
    ): Response<NotificacionDto>

    @POST("api/Notificaciones")
    suspend fun registrarNotificacion(
        @Body notificacion: NotificacionDto
    ): Response<Unit>

    @PUT("api/Notificaciones/{id}")
    suspend fun actualizarNotificacion(
        @Path("id") id: Int,
        @Body notificacion: NotificacionDto
    ): Response<Unit>

    @DELETE("api/Notificaciones/{id}")
    suspend fun eliminarNotificacion(
        @Path("id") id: Int
    ): Response<Unit>

    // =====================================
// OPERACIONES FINANCIERAS
// =====================================

    @POST("api/OperacionesFinancieras/deudas")
    suspend fun crearDeudaConDesembolso(
        @Body dto: OperacionFinancieraDto
    ): Response<Unit>

    @POST("api/OperacionesFinancieras/prestamos")
    suspend fun crearPrestamoConDesembolso(
        @Body dto: OperacionFinancieraDto
    ): Response<Unit>

    @POST("api/OperacionesFinancieras/deudas/pagos")
    suspend fun registrarPagoFinanciero(
        @Body dto: PagoFinancieroDto
    ): Response<Unit>

    @POST("api/OperacionesFinancieras/prestamos/abonos")
    suspend fun registrarAbonoFinanciero(
        @Body dto: PagoFinancieroDto
    ): Response<Unit>

}