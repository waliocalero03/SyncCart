using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SyncCart.API.Data;
using SyncCart.API.Mappings.Interfaces;
using SyncCart.API.Models.DTOs.User;

namespace SyncCart.API.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class UserController : ControllerBase
    {
        private readonly SyncCartDbContext _dbContext;
        private readonly IUserMapping _userMapping;
        private const int RowsAffectedThreshold = 0; // Define a threshold for rows affected

        public UserController(SyncCartDbContext dbContext, IUserMapping userMapping)
        {
            _dbContext = dbContext;
            _userMapping = userMapping;
        }

        [HttpPost()]
        public IActionResult CreateUser(CreateUserDTO createUserDTO)
        {
            try
            {
                var user = _userMapping.ToUser(createUserDTO);
                _dbContext.Users.Add(user);
                var rowsAffected = _dbContext.SaveChanges();

                if(rowsAffected == RowsAffectedThreshold)
                    return Conflict("User creation failed. No rows were affected in the database.");

                return CreatedAtAction(nameof(CreateUser), new { id = user.Id_User }, user);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"An error occurred while creating the user: {ex.Message}");
            }
        }

        [HttpGet()]
        public async Task<IActionResult> CheckEmail([FromQuery] string email)
        {
            try 
            {
                if (string.IsNullOrWhiteSpace(email))
                {
                    return BadRequest(new { mensaje = "El correo es obligatorio." });
                }

                bool exist = await _dbContext.Users.AnyAsync(u => u.Email.ToLower() == email.ToLower());

                if (exist)
                {
                    return Ok();
                }
                else
                {
                    return NotFound();
                }
            } 
            catch(Exception ex)
            {
                return StatusCode(500, $"An error occurred while checking the email: {ex.Message}");
            }
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginDto loginDto)
        {
            try
            {
                // 1. Buscamos al usuario por correo
                var usuario = await _dbContext.Users
                    .FirstOrDefaultAsync(u => u.Email.ToLower() == loginDto.Email.ToLower());

                // 2. Si no existe, devolvemos 401 (Por seguridad, no digas "el correo no existe", solo "credenciales incorrectas")
                if (usuario == null)
                {
                    return NotFound(new { mensaje = "Credenciales incorrectas." });
                }

                // 3. Verificamos la contraseña
                // NOTA: En un entorno real, NO compares texto plano. Deberías usar BCrypt:
                // if (!BCrypt.Net.BCrypt.Verify(loginDto.Password, usuario.Password))
                if (usuario.Password != loginDto.Password)
                {
                    return Unauthorized(new { mensaje = "Credenciales incorrectas." });
                }

                // 4. Si todo es correcto, mapeamos al DTO de respuesta para no devolver la contraseña
                var response = new UserResponseDTO
                {
                    Id_User = usuario.Id_User,
                    Email = usuario.Email,
                    Id_House = usuario.Id_House
                };

                // Devolvemos 200 OK con los datos del usuario (aquí también se suele devolver un token JWT)
                return Ok(response);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"An error occurred while logging in: {ex.Message}");
            }
        }

        [HttpPut("update/{id}")]
        public async Task<IActionResult> UpdateUser(int id, [FromBody] UpdateUserDto updateDto)
        {
            // 1. Find the user in the database
            var user = await _dbContext.Users.FindAsync(id);

            if (user == null)
            {
                return NotFound(new { message = $"User with ID {id} not found." });
            }

            // 2. If the email is being updated, verify it is not taken by another user
            if (!string.IsNullOrWhiteSpace(updateDto.Email) &&
                !user.Email.Equals(updateDto.Email, StringComparison.CurrentCultureIgnoreCase))
            {
                bool emailExists = await _dbContext.Users
                    .AnyAsync(u => u.Email.ToLower() == updateDto.Email.ToLower());
                
                if (emailExists)
                {
                    return Conflict(new { message = "The new email is already in use by another account." });
                }

                user.Email = updateDto.Email;
            }

            // 3. Update the password if provided
            if (!string.IsNullOrWhiteSpace(updateDto.Password))
            {
                // NOTE: Remember to hash the password in a real-world scenario (e.g., using BCrypt)
                user.Password = updateDto.Password;
            }

            // 4. Update the Foreign Key if a new one is provided
            if (updateDto.Id_House.HasValue)
            {
                user.Id_House = updateDto.Id_House.Value;
            }

            try
            {
                // 5. Save changes to the database
                await _dbContext.SaveChangesAsync();
            }
            catch (DbUpdateException)
            {
                return StatusCode(500, new { message = "An error occurred while updating the database." });
            }

            // 6. Return 204 No Content (Standard for successful PUT requests) 
            // Or you can return 200 OK with the updated UserResponseDto
            return NoContent();
        }
    }
}
