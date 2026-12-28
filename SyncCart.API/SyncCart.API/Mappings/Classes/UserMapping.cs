using Riok.Mapperly.Abstractions;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.User;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings
{
    [Mapper]
    public partial class UserMapping : IUserMapping
    {

        [MapperIgnoreTarget(nameof(User.Id_User))]
        [MapperIgnoreTarget(nameof(User.Id_House))]
        [MapperIgnoreTarget(nameof(User.House))]
        [MapperIgnoreTarget(nameof(User.CreatedNecessities))]
        [MapperIgnoreTarget(nameof(User.GetNecessities))]
        public partial User ToUser(CreateUserDTO createUserDTO);
    }
}
