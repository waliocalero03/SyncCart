using FluentAssertions;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.AspNetCore.TestHost;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using SyncCart.API.Data;
using SyncCart.API.IntegrationsTests.Models;
using SyncCart.API.Models.DTOs.User;
using System.Net.Http.Json;

namespace SyncCart.API.IntegrationsTests
{
    internal class UserControllerTesting : WebApplicationFactory<Program>
    {
        #region Configuration

        protected override void ConfigureWebHost(IWebHostBuilder builder)
        {
            builder.ConfigureTestServices(services =>
            {
                // Remove the existing DbContext configuration of the API program
                services.RemoveAll<DbContextOptions<SyncCartDbContext>>();

                // Get the new connection string for testing
                var connectionString = GetConnectionString();

                services.AddDbContext<SyncCartDbContext>(options =>
                {
                    options.UseNpgsql(connectionString);
                });

                // We make sure to delete the database
                var dbContext = CreateDbContext(services);
                dbContext.Database.EnsureDeleted();
            });
            base.ConfigureWebHost(builder);
        }

        private string? GetConnectionString()
        {
            var configuration = new ConfigurationBuilder()
                .AddUserSecrets<UserControllerTesting>()
                .Build();

            const string nameConnectionString = "DefaultConnection";
            return configuration.GetConnectionString(nameConnectionString);
        }

        private SyncCartDbContext CreateDbContext(IServiceCollection serviceCollection)
        {
            var serviceProvider = serviceCollection.BuildServiceProvider();
            var scope = serviceProvider.CreateScope();
            var dbContext = scope.ServiceProvider.GetRequiredService<SyncCartDbContext>();
            return dbContext;
        }

        #endregion

        #region Testing

        [Fact]
        public async Task CreateUser()
        {
            var aplication = new UserControllerTesting();

            CreateUserDTO body = new()
            {
                Email = "testing@testing.com",
                Password = "Testing123"
            };

            var client = aplication.CreateClient();

            var response = await client.PostAsJsonAsync("/api/user", body);

            const int idCreationUser = 1;

            // Results for method
            response.EnsureSuccessStatusCode();
            var matchResponse = await response.Content.ReadFromJsonAsync<CreateUserReponse>();
            matchResponse?.Id_User.Should().BePositive();
            matchResponse?.Id_User.Should().Equals(idCreationUser);
        }

        [Fact]
        public async Task CheckEmailNotFound()
        {
            var aplication = new UserControllerTesting();
            const string email = "email.notfound@example.com";

            var client = aplication.CreateClient();
            var response = await client.GetAsync($"/api/user?email={email}");

            response.StatusCode.Should().Be(System.Net.HttpStatusCode.NotFound);
        }

        [Fact]
        public async Task CheckEmailFound()
        {
            var aplication = new UserControllerTesting();
            const string email = "email.found@example.com";

            var body = new CreateUserDTO
            {
                Email = email,
                Password = "Password123"
            };

            var client = aplication.CreateClient();

            var responsePost = await client.PostAsJsonAsync("/api/user", body);
            responsePost.EnsureSuccessStatusCode();

            var responseGet = await client.GetAsync($"/api/user?email={email}");
            responseGet.StatusCode.Should().Be(System.Net.HttpStatusCode.OK);
        }


        #endregion
    }
}
