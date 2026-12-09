using Aplicada1.Core;
using BolsilloFeliz.Application.DTOs;
using BolsilloFeliz.Domain.Entities;
using BolsilloFeliz.Infrastructure.Persistence;
using Microsoft.EntityFrameworkCore;
using System.Data;

namespace BolsilloFeliz.Application.Services;

public class OperacionesFinancierasService(
    IDbContextFactory<BolsilloFelizDbContext> contextFactory)
{
    // ==========================================
    // REGISTRAR DEUDA O PRESTAMO
    // ==========================================

    public async Task<Result> CrearFinanciamiento(
        int idUsuario,
        bool esDeuda,
        OperacionFinancieraDto dto)
    {
        await using var contexto =
            await contextFactory.CreateDbContextAsync();

        if (string.IsNullOrWhiteSpace(dto.Nombre))
            return Result.Failure(new Error(
                "NOMBRE_REQUERIDO",
                "Introduce el nombre."));

        if (dto.MontoOriginal <= 0)
            return Result.Failure(new Error(
                "MONTO_INVALIDO",
                "El monto debe ser mayor que cero."));

        if (dto.Fecha == default)
            return Result.Failure(new Error(
                "FECHA_INVALIDA",
                "Introduce una fecha válida."));

        if (dto.FechaVencimiento.HasValue &&
            dto.FechaVencimiento.Value < dto.Fecha)
            return Result.Failure(new Error(
                "FECHA_VENCIMIENTO_INVALIDA",
                "La fecha de vencimiento no puede ser anterior a la fecha inicial."));

        if (dto.CuotaMensual.HasValue &&
            dto.CuotaMensual.Value <= 0)
            return Result.Failure(new Error(
                "CUOTA_INVALIDA",
                "La cuota mensual debe ser mayor que cero."));

        var estadosPermitidos = esDeuda
            ? new[] { "Activa", "Pagada", "Vencida", "Cancelada" }
            : new[] { "Activo", "Pagado", "Vencido", "Cancelado" };

        if (!estadosPermitidos.Contains(dto.Estado))
            return Result.Failure(new Error(
                "ESTADO_INVALIDO",
                "El estado seleccionado no es válido."));

        var existeEntidad = await contexto.Entidades
            .AnyAsync(x =>
                x.IdEntidad == dto.IdEntidad &&
                x.IdUsuario == idUsuario);

        if (!existeEntidad)
            return Result.Failure(new Error(
                "ENTIDAD_NO_EXISTE",
                "La entidad no pertenece al usuario."));

        Transaccion? transaccion = null;

        // El desembolso es opcional.
        if (dto.RegistrarDesembolso)
        {
            var estadoInicial = esDeuda
                ? "Activa"
                : "Activo";

            if (dto.Estado != estadoInicial)
                return Result.Failure(new Error(
                    "ESTADO_DESEMBOLSO_INVALIDO",
                    $"Para registrar un desembolso, el estado debe ser {estadoInicial}."));

            if (!dto.IdCuenta.HasValue)
                return Result.Failure(new Error(
                    "CUENTA_REQUERIDA",
                    "Selecciona una cuenta para el desembolso."));

            var cuenta = await contexto.Cuentas
                .FirstOrDefaultAsync(x =>
                    x.IdCuenta == dto.IdCuenta.Value &&
                    x.IdUsuario == idUsuario);

            if (cuenta is null)
                return Result.Failure(new Error(
                    "CUENTA_NO_EXISTE",
                    "La cuenta no pertenece al usuario."));

            var tipo = esDeuda
                ? "Deuda recibida"
                : "Prestamo otorgado";

            transaccion = CrearTransaccion(
                idUsuario,
                cuenta.IdCuenta,
                dto.Nombre,
                dto.MontoOriginal,
                tipo,
                dto.Fecha,
                dto.Descripcion);
        }

        if (esDeuda)
        {
            var deuda = new Deuda
            {
                IdUsuario = idUsuario,
                IdEntidad = dto.IdEntidad,
                Nombre = dto.Nombre.Trim(),
                MontoOriginal = dto.MontoOriginal,
                FechaDeuda = dto.Fecha,
                FechaVencimiento = dto.FechaVencimiento,
                CuotaMensual = dto.CuotaMensual,
                Estado = dto.Estado,
                Descripcion = dto.Descripcion,
                Transaccione = transaccion
            };

            contexto.Deudas.Add(deuda);
        }
        else
        {
            var prestamo = new Prestamo
            {
                IdUsuario = idUsuario,
                IdEntidad = dto.IdEntidad,
                Nombre = dto.Nombre.Trim(),
                MontoOriginal = dto.MontoOriginal,
                FechaPrestamo = dto.Fecha,
                FechaVencimiento = dto.FechaVencimiento,
                CuotaMensual = dto.CuotaMensual,
                Estado = dto.Estado,
                Descripcion = dto.Descripcion,
                Transaccione = transaccion
            };

            contexto.Prestamos.Add(prestamo);
        }

        return Result.Success(
            await contexto.SaveChangesAsync() > 0);
    }

    // ==========================================
    // REGISTRAR PAGO O ABONO
    // ==========================================

    public async Task<Result> RegistrarPago(
        int idUsuario,
        bool esDeuda,
        PagoFinancieroDto dto)
    {
        if (dto.Monto <= 0)
            return Result.Failure(new Error(
                "MONTO_INVALIDO",
                "El monto debe ser mayor que cero."));

        if (dto.Fecha == default)
            return Result.Failure(new Error(
                "FECHA_INVALIDA",
                "Introduce una fecha válida."));

        await using var contexto =
            await contextFactory.CreateDbContextAsync();

        await using var operacion =
            await contexto.Database.BeginTransactionAsync(
                IsolationLevel.Serializable);

        var cuenta = await contexto.Cuentas
            .FirstOrDefaultAsync(x =>
                x.IdCuenta == dto.IdCuenta &&
                x.IdUsuario == idUsuario);

        if (cuenta is null)
            return Result.Failure(new Error(
                "CUENTA_NO_EXISTE",
                "La cuenta no pertenece al usuario."));

        Result resultado;

        if (esDeuda)
        {
            resultado = await RegistrarPagoDeuda(
                contexto,
                idUsuario,
                cuenta,
                dto);
        }
        else
        {
            resultado = await RegistrarAbonoPrestamo(
                contexto,
                idUsuario,
                cuenta,
                dto);
        }

        if (resultado.IsFailure)
            return resultado;

        var guardado =
            await contexto.SaveChangesAsync() > 0;

        if (!guardado)
            return Result.Failure(new Error(
                "OPERACION_NO_GUARDADA",
                "No se pudo registrar la operación."));

        await operacion.CommitAsync();

        return Result.Success(true);
    }

    // ==========================================
    // PAGO DE DEUDA
    // ==========================================

    private static async Task<Result> RegistrarPagoDeuda(
        BolsilloFelizDbContext contexto,
        int idUsuario,
        Cuenta cuenta,
        PagoFinancieroDto dto)
    {
        var deuda = await contexto.Deudas
            .Include(x => x.Transaccione)
                .ThenInclude(x => x!.Cuenta)
            .FirstOrDefaultAsync(x =>
                x.IdDeuda == dto.IdFinanciamiento &&
                x.IdUsuario == idUsuario);

        if (deuda is null)
            return Result.Failure(new Error(
                "DEUDA_NO_EXISTE",
                "La deuda no pertenece al usuario."));

        if (deuda.Estado != "Activa" &&
            deuda.Estado != "Vencida")
            return Result.Failure(new Error(
                "ESTADO_INVALIDO",
                "La deuda no admite pagos."));

        if (dto.Fecha < deuda.FechaDeuda)
            return Result.Failure(new Error(
                "FECHA_INVALIDA",
                "El pago no puede ser anterior a la deuda."));

        var moneda =
            deuda.Transaccione?.Cuenta?.IdMoneda;

        if (moneda.HasValue &&
            moneda.Value != cuenta.IdMoneda)
            return Result.Failure(new Error(
                "MONEDAS_DISTINTAS",
                "La cuenta debe utilizar la misma moneda del desembolso."));

        var totalPagado = await contexto.DetallesDeudas
            .Where(x =>
                x.IdDeuda == deuda.IdDeuda &&
                x.IdUsuario == idUsuario)
            .SumAsync(x => (decimal?)x.MontoPagado) ?? 0;

        var pendiente =
            deuda.MontoOriginal - totalPagado;

        if (dto.Monto > pendiente)
            return Result.Failure(new Error(
                "MONTO_EXCEDIDO",
                "El pago supera el monto pendiente."));

        var transaccion = CrearTransaccion(
            idUsuario,
            cuenta.IdCuenta,
            deuda.Nombre,
            dto.Monto,
            "Pago de deuda",
            dto.Fecha,
            dto.Descripcion);

        var detalle = new DetalleDeuda
        {
            IdUsuario = idUsuario,
            IdDeuda = deuda.IdDeuda,
            MontoPagado = dto.Monto,
            FechaPago = dto.Fecha.ToDateTime(
                TimeOnly.MinValue),
            Descripcion = dto.Descripcion,
            Transaccione = transaccion
        };

        contexto.DetallesDeudas.Add(detalle);

        if (totalPagado + dto.Monto ==
            deuda.MontoOriginal)
        {
            deuda.Estado = "Pagada";
        }

        return Result.Success(true);
    }

    // ==========================================
    // ABONO DE PRESTAMO
    // ==========================================

    private static async Task<Result> RegistrarAbonoPrestamo(
        BolsilloFelizDbContext contexto,
        int idUsuario,
        Cuenta cuenta,
        PagoFinancieroDto dto)
    {
        var prestamo = await contexto.Prestamos
            .Include(x => x.Transaccione)
                .ThenInclude(x => x!.Cuenta)
            .FirstOrDefaultAsync(x =>
                x.IdPrestamo == dto.IdFinanciamiento &&
                x.IdUsuario == idUsuario);

        if (prestamo is null)
            return Result.Failure(new Error(
                "PRESTAMO_NO_EXISTE",
                "El préstamo no pertenece al usuario."));

        if (prestamo.Estado != "Activo" &&
            prestamo.Estado != "Vencido")
            return Result.Failure(new Error(
                "ESTADO_INVALIDO",
                "El préstamo no admite abonos."));

        if (dto.Fecha < prestamo.FechaPrestamo)
            return Result.Failure(new Error(
                "FECHA_INVALIDA",
                "El abono no puede ser anterior al préstamo."));

        var moneda =
            prestamo.Transaccione?.Cuenta?.IdMoneda;

        if (moneda.HasValue &&
            moneda.Value != cuenta.IdMoneda)
            return Result.Failure(new Error(
                "MONEDAS_DISTINTAS",
                "La cuenta debe utilizar la misma moneda del desembolso."));

        var totalAbonado = await contexto.DetallesPrestamos
            .Where(x =>
                x.IdPrestamo == prestamo.IdPrestamo &&
                x.IdUsuario == idUsuario)
            .SumAsync(x => (decimal?)x.MontoPagado) ?? 0;

        var pendiente =
            prestamo.MontoOriginal - totalAbonado;

        if (dto.Monto > pendiente)
            return Result.Failure(new Error(
                "MONTO_EXCEDIDO",
                "El abono supera el monto pendiente."));

        var transaccion = CrearTransaccion(
            idUsuario,
            cuenta.IdCuenta,
            prestamo.Nombre,
            dto.Monto,
            "Abono de prestamo",
            dto.Fecha,
            dto.Descripcion);

        var detalle = new DetallePrestamo
        {
            IdUsuario = idUsuario,
            IdPrestamo = prestamo.IdPrestamo,
            MontoPagado = dto.Monto,
            FechaPago = dto.Fecha.ToDateTime(
                TimeOnly.MinValue),
            Descripcion = dto.Descripcion,
            Transaccione = transaccion
        };

        contexto.DetallesPrestamos.Add(detalle);

        if (totalAbonado + dto.Monto ==
            prestamo.MontoOriginal)
        {
            prestamo.Estado = "Pagado";
        }

        return Result.Success(true);
    }

    // ==========================================
    // CREAR TRANSACCION
    // ==========================================

    private static Transaccion CrearTransaccion(
        int idUsuario,
        int idCuenta,
        string nombre,
        decimal monto,
        string tipo,
        DateOnly fecha,
        string? descripcion)
    {
        var titulo = $"{tipo}: {nombre.Trim()}";

        if (titulo.Length > 120)
            titulo = titulo[..120];

        return new Transaccion
        {
            IdUsuario = idUsuario,
            IdCuenta = idCuenta,
            Nombre = titulo,
            Monto = monto,
            Tipo = tipo,
            Fecha = fecha.ToDateTime(
                TimeOnly.MinValue),
            Descripcion = descripcion,
            Estado = "Completada"
        };
    }
}