using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using SausageShop.Data;
using SausageShop.Models;
using System.Text.Json;

namespace SausageShop.Controllers
{
    public class CartController : Controller
    {
        private readonly AppDbContext _db;
        private const string CartKey = "Cart";
        public CartController(AppDbContext db) { _db = db; }

        private List<CartItem> GetCart()
        {
            var json = HttpContext.Session.GetString(CartKey);
            return string.IsNullOrEmpty(json)
                ? new List<CartItem>()
                : JsonSerializer.Deserialize<List<CartItem>>(json)!;
        }

        private void SaveCart(List<CartItem> cart)
        {
            HttpContext.Session.SetString(CartKey, JsonSerializer.Serialize(cart));
        }

        public IActionResult Index()
        {
            return View(GetCart());
        }

        public async Task<IActionResult> Add(int id, int qty = 1)
        {
            if (HttpContext.Session.GetInt32("UserId") == null)
                return RedirectToAction("Login", "Account",
                    new { returnUrl = $"/Cart" });

            var product = await _db.Products.FindAsync(id);
            if (product == null) return NotFound();

            var cart = GetCart();
            var item = cart.FirstOrDefault(c => c.ProductId == id);
            if (item != null)
                item.Quantity += qty;
            else
                cart.Add(new CartItem
                {
                    ProductId = product.Id,
                    ProductName = product.Name,
                    ImageUrl = product.ImageUrl,
                    UnitPrice = product.Price,
                    Quantity = qty
                });

            SaveCart(cart);
            return RedirectToAction("Index");
        }

        public IActionResult Update(int id, int qty)
        {
            var cart = GetCart();
            var item = cart.FirstOrDefault(c => c.ProductId == id);
            if (item != null)
            {
                if (qty <= 0) cart.Remove(item);
                else item.Quantity = qty;
            }
            SaveCart(cart);
            return RedirectToAction("Index");
        }

        public IActionResult Remove(int id)
        {
            var cart = GetCart();
            cart.RemoveAll(c => c.ProductId == id);
            SaveCart(cart);
            return RedirectToAction("Index");
        }

        public IActionResult Checkout()
        {
            if (HttpContext.Session.GetInt32("UserId") == null)
                return RedirectToAction("Login", "Account",
                    new { returnUrl = "/Cart/Checkout" });

            var cart = GetCart();
            if (!cart.Any()) return RedirectToAction("Index");
            return View(cart);
        }

        [HttpPost]
        public async Task<IActionResult> Checkout(string address, string? note)
        {
            var userId = HttpContext.Session.GetInt32("UserId");
            if (userId == null)
                return RedirectToAction("Login", "Account");

            var cart = GetCart();
            if (!cart.Any()) return RedirectToAction("Index");

            var order = new Order
            {
                UserId = userId.Value,
                TotalAmount = cart.Sum(c => c.Total),
                Address = address,
                Note = note,
                Status = 0,
                OrderDate = DateTime.Now
            };

            _db.Orders.Add(order);
            await _db.SaveChangesAsync();

            foreach (var item in cart)
            {
                _db.OrderDetails.Add(new OrderDetail
                {
                    OrderId = order.Id,
                    ProductId = item.ProductId,
                    Quantity = item.Quantity,
                    UnitPrice = item.UnitPrice
                });
                // Sua BUG-23: tru ton kho khi dat hang - Lan LTT
                var sp = await _db.Products.FindAsync(item.ProductId);
                if (sp != null) sp.Stock -= item.Quantity;
            }

            await _db.SaveChangesAsync();
            SaveCart(new List<CartItem>());

            TempData["Success"] = $"Đặt hàng thành công! Mã đơn hàng: #{order.Id}";
            return RedirectToAction("Index", "Home");
        }
    }
}