namespace SyncCart.API.Models.DTOs.Necessities
{
    public class UpdateNecessityDTO
    {
        public string Name { get; set; } = string.Empty;
        public int Id_State { get; set; }
        public int? Id_User_Get { get; set; }
    }
}
