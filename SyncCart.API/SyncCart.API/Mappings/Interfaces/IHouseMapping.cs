using SyncCart.API.Models.DTOs.House;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings.Interfaces
{
    public interface IHouseMapping
    {
        HouseDto ToDto(House house);
        List<HouseDto> ToDtoList(List<House> houses);
        House ToEntity(CreateHouseDTO dto, string code);
        void UpdateEntity(UpdateHouseDTO dto, House house);
    }
}
