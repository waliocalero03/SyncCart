namespace SyncCart.API.Models.DTOs.Necessities
{
    public class CreateNecessityDTO
    {
        public string Name { get; set; } = string.Empty;
        public int Id_State { get; set; }
        public int Id_CreationUser { get; set; }
        public int Id_House { get; set; }
    }
}
