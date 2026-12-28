namespace SyncCart.API.Models.Entities
{
    public class Necessity
    {
        public int Id_Necessity { get; set; }
        public required string Name { get; set; }
        public DateTime Date_Created { get; set; }

        // Foreign Keys
        public int Id_State { get; set; }
        public int Id_CreationUser { get; set; }
        public int? Id_User_Get { get; set; }
        public int Id_House { get; set; }

        // Navigation properties
        public State? State { get; set; }
        public User? CreationUser { get; set; }
        public User? UserGet { get; set; }
        public House? House { get; set; }
    }
}
