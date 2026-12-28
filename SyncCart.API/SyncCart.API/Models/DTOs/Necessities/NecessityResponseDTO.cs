namespace SyncCart.API.Models.DTOs.Necessities
{
    public class NecessityResponseDTO
    {
        public int Id_Necessity { get; set; }
        public string Name { get; set; } = string.Empty;
        public DateTime Date_Created { get; set; }

        public int Id_State { get; set; }
        public string? StateName { get; set; }

        public int Id_CreationUser { get; set; }
        public string? CreationUserEmail { get; set; }

        public int? Id_User_Get { get; set; }
        public string? UserGetEmail { get; set; }

        public int Id_House { get; set; }
        public string? HouseName { get; set; }
    }
}
