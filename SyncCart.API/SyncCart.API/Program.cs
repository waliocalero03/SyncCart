using Microsoft.EntityFrameworkCore;
using Scalar.AspNetCore;
using SyncCart.API.Data;
using SyncCart.API.Mappings;
using SyncCart.API.Mappings.Classes;
using SyncCart.API.Mappings.Interfaces;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.

// Configurar Entity Framework
var connectionString = builder.Configuration.GetConnectionString("DefaultConnection");
builder.Services.AddDbContext<SyncCartDbContext>(options =>
    options.UseNpgsql(connectionString));

builder.Services.AddControllers();
// Learn more about configuring OpenAPI at https://aka.ms/aspnet/openapi
builder.Services.AddOpenApi();

builder.Services.AddScoped<IUserMapping, UserMapping>();
builder.Services.AddScoped<IHouseMapping, HouseMapping>();
builder.Services.AddSingleton<INecessitiesMapping, NecessityMapping>();

var app = builder.Build();

// Aplicar migraciones pendientes automáticamente al arrancar
using (var scope = app.Services.CreateScope())
{
    var dbContext = scope.ServiceProvider.GetRequiredService<SyncCartDbContext>();
    dbContext.Database.Migrate();
}

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
    app.MapScalarApiReference();
}

app.UseHttpsRedirection();

app.UseAuthorization();

app.MapControllers();

app.Run();
