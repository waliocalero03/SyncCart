namespace SyncCart.API.Models.DTOs.User
{
    public class UpdateUserDto
    {
        public string? Email { get; set; }
        public string? Password { get; set; }
        public int? Id_House { get; set; }
    }
}
