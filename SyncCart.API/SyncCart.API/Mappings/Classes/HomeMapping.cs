using Riok.Mapperly.Abstractions;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.House;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings.Classes
{
    [Mapper]
    public partial class HouseMapping : IHouseMapping
    {
        [MapperIgnoreSource(nameof(House.Necessities))]
        [MapperIgnoreSource(nameof(House.Users))]
        public partial HouseDto ToDto(House house);
        public partial List<HouseDto> ToDtoList(List<House> houses);

        [MapperIgnoreTarget(nameof(House.Id_House))]
        [MapperIgnoreTarget(nameof(House.Necessities))]
        [MapperIgnoreTarget(nameof(House.Users))]
        public partial House ToEntity(CreateHouseDTO dto, string code);

        [MapperIgnoreTarget(nameof(House.Id_House))]
        [MapperIgnoreTarget(nameof(House.Code))]
        [MapperIgnoreTarget(nameof(House.Necessities))]
        [MapperIgnoreTarget(nameof(House.Users))]
        public partial void UpdateEntity(UpdateHouseDTO dto, House house);
    }
}
