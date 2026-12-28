using System;
using Microsoft.EntityFrameworkCore.Migrations;
using Npgsql.EntityFrameworkCore.PostgreSQL.Metadata;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace SyncCart.API.Migrations
{
    /// <inheritdoc />
    public partial class InitialCreate : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "Houses",
                columns: table => new
                {
                    Id_House = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "text", nullable: false),
                    Code = table.Column<string>(type: "text", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Houses", x => x.Id_House);
                });

            migrationBuilder.CreateTable(
                name: "States",
                columns: table => new
                {
                    Id_State = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "text", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_States", x => x.Id_State);
                });

            migrationBuilder.CreateTable(
                name: "Users",
                columns: table => new
                {
                    Id_User = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Email = table.Column<string>(type: "text", nullable: false),
                    Password = table.Column<string>(type: "text", nullable: false),
                    Id_House = table.Column<int>(type: "integer", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Users", x => x.Id_User);
                    table.ForeignKey(
                        name: "FK_Users_Houses_Id_House",
                        column: x => x.Id_House,
                        principalTable: "Houses",
                        principalColumn: "Id_House",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "Necessities",
                columns: table => new
                {
                    Id_Necessity = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "text", nullable: false),
                    Date_Created = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    Id_State = table.Column<int>(type: "integer", nullable: false),
                    Id_CreationUser = table.Column<int>(type: "integer", nullable: false),
                    Id_User_Get = table.Column<int>(type: "integer", nullable: false),
                    Id_House = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Necessities", x => x.Id_Necessity);
                    table.ForeignKey(
                        name: "FK_Necessities_Houses_Id_House",
                        column: x => x.Id_House,
                        principalTable: "Houses",
                        principalColumn: "Id_House",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_Necessities_States_Id_State",
                        column: x => x.Id_State,
                        principalTable: "States",
                        principalColumn: "Id_State",
                        onDelete: ReferentialAction.Restrict);
                    table.ForeignKey(
                        name: "FK_Necessities_Users_Id_CreationUser",
                        column: x => x.Id_CreationUser,
                        principalTable: "Users",
                        principalColumn: "Id_User",
                        onDelete: ReferentialAction.Restrict);
                    table.ForeignKey(
                        name: "FK_Necessities_Users_Id_User_Get",
                        column: x => x.Id_User_Get,
                        principalTable: "Users",
                        principalColumn: "Id_User",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.InsertData(
                table: "States",
                columns: new[] { "Id_State", "Name" },
                values: new object[,]
                {
                    { 1, "Pending" },
                    { 2, "Bought" }
                });

            migrationBuilder.CreateIndex(
                name: "IX_Necessities_Id_CreationUser",
                table: "Necessities",
                column: "Id_CreationUser");

            migrationBuilder.CreateIndex(
                name: "IX_Necessities_Id_House",
                table: "Necessities",
                column: "Id_House");

            migrationBuilder.CreateIndex(
                name: "IX_Necessities_Id_State",
                table: "Necessities",
                column: "Id_State");

            migrationBuilder.CreateIndex(
                name: "IX_Necessities_Id_User_Get",
                table: "Necessities",
                column: "Id_User_Get");

            migrationBuilder.CreateIndex(
                name: "IX_Users_Id_House",
                table: "Users",
                column: "Id_House");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "Necessities");

            migrationBuilder.DropTable(
                name: "States");

            migrationBuilder.DropTable(
                name: "Users");

            migrationBuilder.DropTable(
                name: "Houses");
        }
    }
}
