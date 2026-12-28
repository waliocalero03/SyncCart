using Riok.Mapperly.Abstractions;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.Necessities;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings.Classes
{
    [Mapper]
    public partial class NecessityMapping : INecessitiesMapping
    {
        [MapProperty(nameof(Necessity.State.Name), nameof(NecessityResponseDTO.StateName))]
        [MapProperty(nameof(Necessity.CreationUser.Email), nameof(NecessityResponseDTO.CreationUserEmail))]
        [MapProperty(nameof(Necessity.UserGet.Email), nameof(NecessityResponseDTO.UserGetEmail))]
        [MapProperty(nameof(Necessity.House.Name), nameof(NecessityResponseDTO.HouseName))]
        public partial NecessityResponseDTO ToResponseDto(Necessity necessity);

        public partial List<NecessityResponseDTO> ToResponseDtoList(IEnumerable<Necessity> necessities);

        [MapperIgnoreTarget(nameof(Necessity.Id_Necessity))]
        [MapperIgnoreTarget(nameof(Necessity.Date_Created))]
        [MapperIgnoreTarget(nameof(Necessity.Id_User_Get))]
        [MapperIgnoreTarget(nameof(Necessity.State))]
        [MapperIgnoreTarget(nameof(Necessity.CreationUser))]
        [MapperIgnoreTarget(nameof(Necessity.UserGet))]
        [MapperIgnoreTarget(nameof(Necessity.House))]
        public partial Necessity ToEntity(CreateNecessityDTO dto);

        [MapperIgnoreTarget(nameof(Necessity.Id_Necessity))]
        [MapperIgnoreTarget(nameof(Necessity.Date_Created))]
        [MapperIgnoreTarget(nameof(Necessity.Id_CreationUser))]
        [MapperIgnoreTarget(nameof(Necessity.Id_House))]
        [MapperIgnoreTarget(nameof(Necessity.State))]
        [MapperIgnoreTarget(nameof(Necessity.CreationUser))]
        [MapperIgnoreTarget(nameof(Necessity.UserGet))]
        [MapperIgnoreTarget(nameof(Necessity.House))]
        public partial void UpdateEntity(UpdateNecessityDTO dto, Necessity necessity);
    }
}