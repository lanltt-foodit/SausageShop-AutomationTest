using Microsoft.AspNetCore.Mvc;
using SausageShop.Controllers;

namespace SausageShop.UnitTests;

/// <summary>
/// UT-17..UT-18: kiem thu AccountController.Login (cac nhanh bao loi)
/// Cac nhanh nay tra ve truoc khi dung Session nen goi truc tiep duoc
/// Tac gia: Lan LTT
/// </summary>
public class AccountControllerTests
{
    [Fact(DisplayName = "UT-17: Login email rỗng → 'Vui lòng nhập đầy đủ thông tin'")]
    public async Task UT17_EmailRong()
    {
        // Arrange
        var ctrl = new AccountController(DbGia.Tao());

        // Act
        var kq = await ctrl.Login("", "123456", null);

        // Assert
        Assert.IsType<ViewResult>(kq);
        Assert.Equal("Vui lòng nhập đầy đủ thông tin", (string)ctrl.ViewBag.Error);
    }

    [Fact(DisplayName = "UT-18: Login sai mật khẩu → 'Email hoặc mật khẩu không đúng'")]
    public async Task UT18_SaiMatKhau()
    {
        var ctrl = new AccountController(DbGia.Tao());
        var kq = await ctrl.Login("khachhang1@gmail.com", "sai", null);
        Assert.IsType<ViewResult>(kq);
        Assert.Equal("Email hoặc mật khẩu không đúng", (string)ctrl.ViewBag.Error);
    }
}