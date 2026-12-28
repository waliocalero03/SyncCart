using SyncCart.API.Models.DTOs.Necessities;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings.Interfaces
{
    public interface INecessitiesMapping
    {
        NecessityResponseDTO ToResponseDto(Necessity necessity);
        List<NecessityResponseDTO> ToResponseDtoList(IEnumerable<Necessity> necessities);
        Necessity ToEntity(CreateNecessityDTO dto);
        void UpdateEntity(UpdateNecessityDTO dto, Necessity necessity);
    }
}
