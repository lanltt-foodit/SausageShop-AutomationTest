using SausageShop.Models;

namespace SausageShop.UnitTests;

/// <summary>
/// UT-01..UT-07: kiem thu cac lop Model (CartItem.Total, gia tri mac dinh)
/// Viet theo mau AAA: Arrange (chuan bi) - Act (thuc hien) - Assert (kiem tra)
/// Tac gia: Lan LTT
/// </summary>
public class ModelTests
{
    [Fact(DisplayName = "UT-01: Thành tiền = đơn giá x số lượng (35000 x 2)")]
    public void UT01_ThanhTien()
    {
        // Arrange
        var item = new CartItem { UnitPrice = 35000, Quantity = 2 };

        // Act
        decimal ketQua = item.Total;

        // Assert
        Assert.Equal(70000m, ketQua);
    }

    [Fact(DisplayName = "UT-02: Số lượng 0 → thành tiền 0 (BVA)")]
    public void UT02_SoLuong0()
    {
        var item = new CartItem { UnitPrice = 35000, Quantity = 0 };
        Assert.Equal(0m, item.Total);
    }

    [Fact(DisplayName = "UT-03: Số lượng 1 → thành tiền = đơn giá (BVA)")]
    public void UT03_SoLuong1()
    {
        var item = new CartItem { UnitPrice = 35000, Quantity = 1 };
        Assert.Equal(35000m, item.Total);
    }

    [Fact(DisplayName = "UT-04: Giá trị lớn 110000 x 100")]
    public void UT04_GiaTriLon()
    {
        var item = new CartItem { UnitPrice = 110000, Quantity = 100 };
        Assert.Equal(11000000m, item.Total);
    }

    [Fact(DisplayName = "UT-05: Product mặc định Stock=100, IsActive=true")]
    public void UT05_ProductMacDinh()
    {
        var sp = new Product();
        Assert.Equal(100, sp.Stock);
        Assert.True(sp.IsActive);
        Assert.Equal("", sp.Name);
    }

    [Fact(DisplayName = "UT-06: User mặc định Role=0 (khách hàng)")]
    public void UT06_UserMacDinh()
    {
        var u = new User();
        Assert.Equal(0, u.Role);
        Assert.Empty(u.Orders);
    }

    [Fact(DisplayName = "UT-07: Order mặc định Status=0 (Mới)")]
    public void UT07_OrderMacDinh()
    {
        var o = new Order();
        Assert.Equal(0, o.Status);
        Assert.Empty(o.OrderDetails);
    }
}