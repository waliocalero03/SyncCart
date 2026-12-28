namespace SyncCart.API.Models.DTOs.User
{
    public class UserResponseDTO
    {
        public int Id_User { get; set; }
        public required string Email { get; set; }
        public int? Id_House { get; set; }
    }
}
