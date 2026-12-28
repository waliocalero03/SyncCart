namespace SyncCart.API.Models.Entities
{
    public class House
    {
        public int Id_House { get; set; }
        public required string Name { get; set; }
        public required string Code { get; set; }

        // Navigation property
        public ICollection<User> Users { get; set; } = new List<User>();
        public ICollection<Necessity> Necessities { get; set; } = new List<Necessity>();
    }
}
