using Aplicada1.Core;
using BolsilloFeliz.Api.Security;
using BolsilloFeliz.Application.DTOs;
using BolsilloFeliz.Application.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace BolsilloFeliz.Api.Controllers;

[Authorize]
[ApiController]
[Route("api/[controller]")]
public class OperacionesFinancierasController(
    OperacionesFinancierasService service)
    : ControllerBase
{
    // ==========================================
    // REGISTRAR DEUDA
    // ==========================================

    [HttpPost("deudas")]
    public async Task<IActionResult> CrearDeuda(
        [FromBody] OperacionFinancieraDto dto)
    {
        var idUsuario = User.ObtenerIdUsuario();

        return await EjecutarAsync(
            () => service.CrearFinanciamiento(
                idUsuario,
                true,
                dto),
            "Deuda registrada correctamente.");
    }

    // ==========================================
    // REGISTRAR PRESTAMO
    // ==========================================

    [HttpPost("prestamos")]
    public async Task<IActionResult> CrearPrestamo(
        [FromBody] OperacionFinancieraDto dto)
    {
        var idUsuario = User.ObtenerIdUsuario();

        return await EjecutarAsync(
            () => service.CrearFinanciamiento(
                idUsuario,
                false,
                dto),
            "Préstamo registrado correctamente.");
    }

    // ==========================================
    // REGISTRAR PAGO DE DEUDA
    // ==========================================

    [HttpPost("deudas/pagos")]
    public async Task<IActionResult> RegistrarPago(
        [FromBody] PagoFinancieroDto dto)
    {
        var idUsuario = User.ObtenerIdUsuario();

        return await EjecutarAsync(
            () => service.RegistrarPago(
                idUsuario,
                true,
                dto),
            "Pago registrado correctamente.");
    }

    // ==========================================
    // REGISTRAR ABONO DE PRESTAMO
    // ==========================================

    [HttpPost("prestamos/abonos")]
    public async Task<IActionResult> RegistrarAbono(
        [FromBody] PagoFinancieroDto dto)
    {
        var idUsuario = User.ObtenerIdUsuario();

        return await EjecutarAsync(
            () => service.RegistrarPago(
                idUsuario,
                false,
                dto),
            "Abono registrado correctamente.");
    }

    // ==========================================
    // MANEJO DE RESULTADOS
    // ==========================================

    private async Task<IActionResult> EjecutarAsync(
        Func<Task<Result>> operacion,
        string mensaje)
    {
        try
        {
            var result = await operacion();

            if (result.IsFailure)
                return Falla(result.Error);

            return StatusCode(
                StatusCodes.Status201Created,
                new { mensaje });
        }
        catch (DbUpdateException)
        {
            return Conflict(new
            {
                codigo = "ERROR_BASE_DATOS",
                mensaje = "No se pudo guardar la operación financiera. Revise los datos relacionados."
            });
        }
    }

    private IActionResult Falla(Error error)
    {
        var cuerpo = new
        {
            codigo = error.Code,
            mensaje = error.Description
        };

        return BadRequest(cuerpo);
    }
}