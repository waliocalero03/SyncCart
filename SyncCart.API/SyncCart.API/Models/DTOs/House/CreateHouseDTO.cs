using System.ComponentModel.DataAnnotations;

namespace SyncCart.API.Models.DTOs.House
{
    public record CreateHouseDTO([Required, MaxLength(100)] string Name);
}
