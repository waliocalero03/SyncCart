using SyncCart.API.Models.DTOs.User;
using SyncCart.API.Models.Entities;

namespace SyncCart.API.Mappings.Interfaces
{
    public interface IUserMapping
    {
        public User ToUser(CreateUserDTO createUserDTO);
    }
}
