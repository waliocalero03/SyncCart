using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SyncCart.API.Data;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.House;

namespace SyncCart.API.Controllers
{

    [ApiController]
    [Route("api/[controller]")]
    public class HouseController : ControllerBase
    {
        private readonly IHouseMapping _homeMapping;
        private const int RowsAffectedThreshold = 0; // Define a threshold for rows affected
        private readonly SyncCartDbContext _dbContext;

        private static string GenerateCode() =>
        $"HSE-{Guid.NewGuid().ToString("N")[..8].ToUpperInvariant()}";

        public HouseController(IHouseMapping homeMapping, SyncCartDbContext dbContext)
        {
            _homeMapping = homeMapping;
            _dbContext = dbContext;
        }

        [HttpGet]
        public async Task<ActionResult<List<HouseDto>>> GetAll(CancellationToken ct)
        {
            var houses = await _dbContext.Houses
                .AsNoTracking()
                .ToListAsync(ct);

            return Ok(_homeMapping.ToDtoList(houses));
        }

        [HttpGet("{id:int}")]
        public async Task<ActionResult<HouseDto>> GetById(int id, CancellationToken ct)
        {
            var house = await _dbContext.Houses
                .AsNoTracking()
                .FirstOrDefaultAsync(h => h.Id_House == id, ct);

            if (house is null)
                return NotFound();

            return Ok(_homeMapping.ToDto(house));
        }

        [HttpGet("code")]
        public async Task<ActionResult<HouseDto>> GetByCode([FromQuery] string code, CancellationToken ct)
        {
            var house = await _dbContext.Houses
                .AsNoTracking()
                .FirstOrDefaultAsync(h => h.Code == code, ct);

            if (house is null)
                return NotFound();
            return Ok(_homeMapping.ToDto(house));
        }

        [HttpPost]
        public async Task<ActionResult<HouseDto>> Create(CreateHouseDTO dto, CancellationToken ct)
        {
            var code = GenerateCode();
            var house = _homeMapping.ToEntity(dto, code);
            _dbContext.Houses.Add(house);
            await _dbContext.SaveChangesAsync(ct);

            var response = _homeMapping.ToDto(house);
            return CreatedAtAction(nameof(GetById), new { id = house.Id_House }, response);
        }

        [HttpPut("{id:int}")]
        public async Task<ActionResult<HouseDto>> Update(int id, UpdateHouseDTO dto, CancellationToken ct)
        {
            var house = await _dbContext.Houses.FindAsync([id], ct);

            if (house is null)
                return NotFound();

            _homeMapping.UpdateEntity(dto, house);
            await _dbContext.SaveChangesAsync(ct);

            return Ok(_homeMapping.ToDto(house));
        }

        [HttpDelete("{id:int}")]
        public async Task<IActionResult> Delete(int id, CancellationToken ct)
        {
            var house = await _dbContext.Houses.FindAsync([id], ct);

            if (house is null)
                return NotFound();

            _dbContext.Houses.Remove(house);
            await _dbContext.SaveChangesAsync(ct);

            return NoContent();
        }
    }
}
