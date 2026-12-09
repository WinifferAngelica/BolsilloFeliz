using System.ComponentModel.DataAnnotations;

namespace BolsilloFeliz.Application.DTOs;

public class OperacionFinancieraDto
{
    public int IdEntidad { get; set; }

    public int? IdCuenta { get; set; }

    public bool RegistrarDesembolso { get; set; }

    [Required, StringLength(120)]
    public string Nombre { get; set; } = null!;

    [Range(typeof(decimal), "0.01", "922337203685477")]
    public decimal MontoOriginal { get; set; }

    public DateOnly Fecha { get; set; }

    public DateOnly? FechaVencimiento { get; set; }

    public decimal? CuotaMensual { get; set; }

    [Required, StringLength(20)]
    public string Estado { get; set; } = null!;

    [StringLength(250)]
    public string? Descripcion { get; set; }
}

public class PagoFinancieroDto
{
    public int IdFinanciamiento { get; set; }

    public int IdCuenta { get; set; }

    [Range(typeof(decimal), "0.01", "922337203685477")]
    public decimal Monto { get; set; }

    public DateOnly Fecha { get; set; }

    [StringLength(250)]
    public string? Descripcion { get; set; }
}