using Microsoft.EntityFrameworkCore;
using SausageShop.Data;
using SausageShop.Models;

namespace SausageShop.UnitTests;

/// <summary>
/// Tao CSDL gia trong bo nho (EF Core InMemory) cho Unit Test
/// Moi lan goi tao 1 CSDL rieng (ten ngau nhien) nen cac test khong anh huong nhau
/// Du lieu: 2 thuong hieu, 2 danh muc, 13 san pham (12 dang ban + 1 da an), 1 khach hang
/// Tac gia: Lan LTT
/// </summary>
public static class DbGia
{
    public static AppDbContext Tao()
    {
        var tuyChon = new DbContextOptionsBuilder<AppDbContext>()
            .UseInMemoryDatabase(Guid.NewGuid().ToString())
            .Options;
        var db = new AppDbContext(tuyChon);

        db.Brands.AddRange(
            new Brand { Id = 1, Name = "CP", SortOrder = 1 },
            new Brand { Id = 2, Name = "LC Foods", SortOrder = 2 });
        db.Categories.AddRange(
            new Category { Id = 1, Name = "Xúc xích tiệt trùng", Slug = "tiet-trung" },
            new Category { Id = 2, Name = "Xúc xích Cocktail", Slug = "cocktail" });

        // SP 1..3 ten co chu "Winner"; id le -> danh muc 1, id chan -> danh muc 2
        // SP 1..6 thuong hieu 1, SP 7..13 thuong hieu 2; SP 13 da an (IsActive = false)
        var ngayGoc = new DateTime(2026, 5, 1);
        for (int i = 1; i <= 13; i++)
        {
            db.Products.Add(new Product
            {
                Id = i,
                Name = i <= 3 ? $"CP Xúc Xích Winner {i}" : $"Xúc xích mẫu {i}",
                Price = 10000 * i,
                CategoryId = i % 2 == 1 ? 1 : 2,
                BrandId = i <= 6 ? 1 : 2,
                IsActive = i != 13,
                CreatedAt = ngayGoc.AddDays(i)
            });
        }

        db.Users.Add(new User
        {
            Id = 1,
            FullName = "Nguyễn Văn An",
            Email = "khachhang1@gmail.com",
            Password = "123456",
            Role = 0
        });

        db.SaveChanges();
        return db;
    }
}