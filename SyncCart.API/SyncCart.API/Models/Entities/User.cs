namespace SyncCart.API.Models.Entities
{
    public class User
    {
        public int Id_User { get; set; }
        public required string Email { get; set; }
        public required string Password { get; set; }

        // Foreign Key
        public int? Id_House { get; set; }

        // Navigation properties
        public House? House { get; set; }
        public ICollection<Necessity> CreatedNecessities { get; set; } = new List<Necessity>();
        public ICollection<Necessity> GetNecessities { get; set; } = new List<Necessity>();
    }
}
