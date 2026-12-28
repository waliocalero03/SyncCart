using Microsoft.EntityFrameworkCore;
using SyncCart.API.Models;
using SyncCart.API.Models.Entities;
using SyncCart.API.Models.Enums;

namespace SyncCart.API.Data
{
    public class SyncCartDbContext : DbContext
    {
        public SyncCartDbContext(DbContextOptions<SyncCartDbContext> options) : base(options)
        {
        }

        public DbSet<User> Users { get; set; }
        public DbSet<House> Houses { get; set; }
        public DbSet<Necessity> Necessities { get; set; }
        public DbSet<State> States { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            // Configurar House
            modelBuilder.Entity<House>(entity =>
            {
                entity.HasKey(e => e.Id_House);
                entity.Property(e => e.Name).IsRequired();
                entity.Property(e => e.Code).IsRequired();
            });

            // Configurar User
            modelBuilder.Entity<User>(entity =>
            {
                entity.HasKey(e => e.Id_User);
                entity.Property(e => e.Email).IsRequired();
                entity.Property(e => e.Password).IsRequired();

                // Relación User -> House (muchos a uno)
                entity.HasOne(e => e.House)
                    .WithMany(h => h.Users)
                    .HasForeignKey(e => e.Id_House)
                    .OnDelete(DeleteBehavior.Cascade);
            });

            // Configurar State (Enum)
            modelBuilder.Entity<State>(entity =>
            {
                entity.HasKey(e => e.Id_State);
                entity.Property(e => e.Name).IsRequired();
            });

            // Configurar Necessity
            modelBuilder.Entity<Necessity>(entity =>
            {
                entity.HasKey(e => e.Id_Necessity);
                entity.Property(e => e.Name).IsRequired();
                entity.Property(e => e.Date_Created).IsRequired();

                // Relación Necessity -> State
                entity.HasOne(e => e.State)
                    .WithMany()
                    .HasForeignKey(e => e.Id_State)
                    .OnDelete(DeleteBehavior.Restrict);

                // Relación Necessity -> User (CreationUser)
                entity.HasOne(e => e.CreationUser)
                    .WithMany(u => u.CreatedNecessities)
                    .HasForeignKey(e => e.Id_CreationUser)
                    .OnDelete(DeleteBehavior.Restrict);

                // Relación Necessity -> User (UserGet)
                entity.HasOne(e => e.UserGet)
                    .WithMany(u => u.GetNecessities)
                    .HasForeignKey(e => e.Id_User_Get)
                    .OnDelete(DeleteBehavior.Restrict);

                // Relación Necessity -> House
                entity.HasOne(e => e.House)
                    .WithMany(h => h.Necessities)
                    .HasForeignKey(e => e.Id_House)
                    .OnDelete(DeleteBehavior.Cascade);
            });

            var estadosSeed = Enum.GetValues(typeof(EnumState))
                .Cast<EnumState>()
                .Select(e => new State
                {
                    Id_State = (int)e,
                    Name = e.ToString()
                });

            modelBuilder.Entity<State>().HasData(estadosSeed);
        }
    }
}
