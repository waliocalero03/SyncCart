using System.ComponentModel.DataAnnotations;

namespace SyncCart.API.Models.DTOs.House
{
    public record UpdateHouseDTO([Required, MaxLength(100)] string Name);
}
