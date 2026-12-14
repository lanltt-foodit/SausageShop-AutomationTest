using Microsoft.AspNetCore.Mvc;
using SausageShop.Controllers;
using SausageShop.Models;

namespace SausageShop.UnitTests;

/// <summary>
/// UT-08..UT-16: kiem thu ProductController.Index va Detail voi CSDL gia (InMemory)
/// Goi truc tiep ham cua controller, doc Model va ViewBag tra ve
/// Tac gia: Lan LTT
/// </summary>
public class ProductControllerTests
{
    // Goi Index va lay danh sach san pham (Model) cung controller de doc ViewBag
    private static async Task<(List<Product> ds, ProductController ctrl)> GoiIndex(
        int? categoryId = null, int? brandId = null, string? search = null, string? sort = null, int page = 1)
    {
        var ctrl = new ProductController(DbGia.Tao());
        var kq = Assert.IsType<ViewResult>(await ctrl.Index(categoryId, brandId, search, sort, page));
        var ds = Assert.IsAssignableFrom<List<Product>>(kq.Model);
        return (ds, ctrl);
    }

    [Fact(DisplayName = "UT-08: Không tham số → 9 SP/trang, Total=12, TotalPages=2")]
    public async Task UT08_MacDinh()
    {
        var (ds, ctrl) = await GoiIndex();
        Assert.Equal(9, ds.Count);
        Assert.Equal(12, (int)ctrl.ViewBag.Total);
        Assert.Equal(2, (int)ctrl.ViewBag.TotalPages);
    }

    [Fact(DisplayName = "UT-09: Lọc categoryId=1 → mọi SP thuộc danh mục 1")]
    public async Task UT09_LocDanhMuc()
    {
        var (ds, _) = await GoiIndex(categoryId: 1);
        Assert.NotEmpty(ds);
        Assert.All(ds, p => Assert.Equal(1, p.CategoryId));
    }

    [Fact(DisplayName = "UT-10: Lọc brandId=2 → mọi SP thuộc thương hiệu 2")]
    public async Task UT10_LocThuongHieu()
    {
        var (ds, _) = await GoiIndex(brandId: 2);
        Assert.NotEmpty(ds);
        Assert.All(ds, p => Assert.Equal(2, p.BrandId));
    }

    [Fact(DisplayName = "UT-11: Tìm 'Winner' → mọi SP chứa 'Winner'")]
    public async Task UT11_TimKiem()
    {
        var (ds, _) = await GoiIndex(search: "Winner");
        Assert.Equal(3, ds.Count);
        Assert.All(ds, p => Assert.Contains("Winner", p.Name));
    }

    [Fact(DisplayName = "UT-12: sort=price_asc → giá tăng dần")]
    public async Task UT12_SapXepGiaTang()
    {
        var (ds, _) = await GoiIndex(sort: "price_asc");
        var gia = ds.Select(p => p.Price).ToList();
        Assert.Equal(gia.OrderBy(x => x).ToList(), gia);
    }

    [Fact(DisplayName = "UT-13: Trang 2 → 3 SP còn lại")]
    public async Task UT13_Trang2()
    {
        var (ds, _) = await GoiIndex(page: 2);
        Assert.Equal(3, ds.Count);
    }

    [Fact(DisplayName = "UT-14: Không hiện SP đã ẩn (IsActive=false)")]
    public async Task UT14_LoaiSpDaAn()
    {
        var (trang1, _) = await GoiIndex();
        var (trang2, _) = await GoiIndex(page: 2);
        var tatCa = trang1.Concat(trang2).ToList();
        Assert.All(tatCa, p => Assert.True(p.IsActive));
        Assert.DoesNotContain(tatCa, p => p.Id == 13);
    }

    [Fact(DisplayName = "UT-15: Detail(9999) → NotFound")]
    public async Task UT15_ChiTietKhongTonTai()
    {
        var ctrl = new ProductController(DbGia.Tao());
        var kq = await ctrl.Detail(9999);
        Assert.IsType<NotFoundResult>(kq);
    }

    [Fact(DisplayName = "UT-16: Detail(1) → SP liên quan ≤4, cùng danh mục, không chứa id 1")]
    public async Task UT16_SanPhamLienQuan()
    {
        var ctrl = new ProductController(DbGia.Tao());
        Assert.IsType<ViewResult>(await ctrl.Detail(1));
        var lienQuan = Assert.IsAssignableFrom<List<Product>>((object)ctrl.ViewBag.Related);
        Assert.InRange(lienQuan.Count, 1, 4);
        Assert.All(lienQuan, p => Assert.Equal(1, p.CategoryId));
        Assert.DoesNotContain(lienQuan, p => p.Id == 1);
    }
}