using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SyncCart.API.Data;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.Necessities;
using SyncCart.API.Models.Entities;
using SyncCart.API.Models.Enums;

namespace SyncCart.API.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class NecessitiesController : ControllerBase
    {
        private readonly SyncCartDbContext _context;
        private readonly INecessitiesMapping _mapper;

        public NecessitiesController(SyncCartDbContext context, INecessitiesMapping mapper)
        {
            _context = context;
            _mapper = mapper;
        }

        // GET: api/Necessities
        [HttpGet]
        public async Task<ActionResult<IEnumerable<NecessityResponseDTO>>> GetNecessities([FromQuery] int? idHouse)
        {
            var query = _context.Necessities
                .Include(n => n.State)
                .Include(n => n.CreationUser)
                .Include(n => n.UserGet)
                .Include(n => n.House)
                .AsQueryable();

            if (idHouse.HasValue)
            {
                query = query.Where(n => n.Id_House == idHouse.Value);
            }

            var necessities = await query
                .OrderByDescending(n => n.Date_Created)
                .ToListAsync();

            return Ok(_mapper.ToResponseDtoList(necessities));
        }

        // GET: api/Necessities/5
        [HttpGet("{id}")]
        public async Task<ActionResult<NecessityResponseDTO>> GetNecessity(int id)
        {
            var necessity = await _context.Necessities
                .Include(n => n.State)
                .Include(n => n.CreationUser)
                .Include(n => n.UserGet)
                .Include(n => n.House)
                .FirstOrDefaultAsync(n => n.Id_Necessity == id);

            if (necessity == null)
            {
                return NotFound(new { message = "Necesidad no encontrada." });
            }

            return Ok(_mapper.ToResponseDto(necessity));
        }

        // POST: api/Necessities
        [HttpPost]
        public async Task<ActionResult<NecessityResponseDTO>> CreateNecessity(CreateNecessityDTO dto)
        {
            if (!await _context.States.AnyAsync(s => s.Id_State == dto.Id_State))
                return BadRequest(new { message = "El estado indicado no existe." });

            if (!await _context.Users.AnyAsync(u => u.Id_User == dto.Id_CreationUser))
                return BadRequest(new { message = "El usuario creador no existe." });

            if (!await _context.Houses.AnyAsync(h => h.Id_House == dto.Id_House))
                return BadRequest(new { message = "La casa indicada no existe." });

            var necessity = _mapper.ToEntity(dto);
            necessity.Name = necessity.Name.Trim();
            necessity.Date_Created = DateTime.UtcNow;

            _context.Necessities.Add(necessity);
            await _context.SaveChangesAsync();

            // Cargar relaciones para devolver el DTO completo
            await _context.Entry(necessity).Reference(n => n.State).LoadAsync();
            await _context.Entry(necessity).Reference(n => n.CreationUser).LoadAsync();
            await _context.Entry(necessity).Reference(n => n.House).LoadAsync();

            return CreatedAtAction(
                nameof(GetNecessity),
                new { id = necessity.Id_Necessity },
                _mapper.ToResponseDto(necessity)
            );
        }

        // PUT: api/Necessities/5
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateNecessity(int id, UpdateNecessityDTO dto)
        {
            var necessity = await _context.Necessities.FindAsync(id);
            if (necessity == null)
            {
                return NotFound(new { message = "Necesidad no encontrada." });
            }

            if (!await _context.States.AnyAsync(s => s.Id_State == dto.Id_State))
                return BadRequest(new { message = "El estado indicado no existe." });

            if (dto.Id_User_Get.HasValue && !await _context.Users.AnyAsync(u => u.Id_User == dto.Id_User_Get.Value))
                return BadRequest(new { message = "El usuario asignado (Id_User_Get) no existe." });

            _mapper.UpdateEntity(dto, necessity);
            necessity.Name = necessity.Name.Trim();

            await _context.SaveChangesAsync();

            return NoContent();
        }

        // PATCH: api/Necessities/5/assign
        [HttpPatch("{id}/assign")]
        public async Task<IActionResult> AssignUser(int id, [FromBody] int idUserGet)
        {
            var necessity = await _context.Necessities.FindAsync(id);
            if (necessity == null) return NotFound();

            if (!await _context.Users.AnyAsync(u => u.Id_User == idUserGet))
                return BadRequest(new { message = "El usuario no existe." });

            necessity.Id_State = (int)EnumState.Bought;
            necessity.Id_User_Get = idUserGet;
            await _context.SaveChangesAsync();

            return NoContent();
        }

        // DELETE: api/Necessities/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteNecessity(int id)
        {
            var necessity = await _context.Necessities.FindAsync(id);
            if (necessity == null)
            {
                return NotFound(new { message = "Necesidad no encontrada." });
            }

            _context.Necessities.Remove(necessity);
            await _context.SaveChangesAsync();

            return NoContent();
        }
    }
}
