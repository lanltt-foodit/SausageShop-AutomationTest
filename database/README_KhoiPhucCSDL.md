# Dữ liệu gốc để chạy lại bộ test SausageShop

**Tác giả:** Lê Thị Tuyết Lan (Lan LTT) – MSSV 22304745 – Kiểm thử phần mềm IT207DL01

Bộ test có tạo thêm tài khoản, đơn hàng, sản phẩm, nên **mỗi lần chạy lại phải khôi phục CSDL về bản gốc**.
Nếu không khôi phục, một số test sẽ fail vì dữ liệu đã thay đổi, không phải vì lỗi của hệ thống
(ví dụ số sản phẩm tăng từ 50 lên 64 làm SanPhamTest fail).

## Các file trong thư mục này

| File | Dùng khi |
|---|---|
| `SausageShopDB_Goc_20261217.bak` | **Bản dùng để chạy test** – máy có SQL Server 2025; đã có user `tester` |
| `SausageShopDB_Goc_20261213.bak` | Bản gốc đầu tiên (trước khi kiểm thử) – chưa có user `tester`, khôi phục xong chạy phần tạo login tester trong `KhoiPhuc_CSDL.sql` |
| `SausageShopDB_Goc_Script.sql` | Máy có SQL Server **cũ hơn** (2019, 2022) – file .bak của bản 2025 không khôi phục được trên bản cũ |
| `KhoiPhuc_CSDL.sql` | Lệnh khôi phục từ file .bak + tạo lại tài khoản `tester` + kiểm tra dữ liệu |

## Cách 1 – Khôi phục từ file .bak (SQL Server 2025)
1. Chép thư mục này vào `D:\SausageShop_Database\` (hoặc sửa biến `@file` trong `KhoiPhuc_CSDL.sql`).
2. Mở SSMS, đăng nhập bằng **Windows Authentication**.
3. Mở `KhoiPhuc_CSDL.sql` → **Execute (F5)**.
4. Kết quả cuối phải là: **SanPhamDangBan = 50, DonHang = 10, KhachHang = 4**.

## Cách 2 – Chạy file script (SQL Server 2019/2022)
1. SSMS → mở `SausageShopDB_Goc_Script.sql` → **Execute (F5)** (script tự tạo CSDL, bảng, view, stored procedure và dữ liệu).
2. Chạy phần "Tạo lại login tester" và "Kiểm tra dữ liệu gốc" trong `KhoiPhuc_CSDL.sql` (bỏ qua phần RESTORE).

## Sau khi khôi phục
- Bật TCP/IP cho instance, cổng **14330** (SQL Server Configuration Manager) để test JDBC kết nối được.
- Chạy web: `run.bat` → http://localhost:5000
- Chạy test theo thứ tự (nhóm chỉ đọc trước, nhóm tạo dữ liệu sau):
  TrangChu → SanPham → ChiTietSP → DangNhap → HopTrang → DangKy → GioHang → ThanhToan → AdminSanPham → AdminDonHang → BaoMat → TichHop → `dotnet test`
- Kết quả mong đợi (sau sửa 3 lỗi): **109 pass / 21 fail** trên 130 test case.

## Tài khoản
| Vai trò | Tài khoản |
|---|---|
| Admin web | admin@sausageshop.vn / 123456 |
| Khách hàng | khachhang1@gmail.com / 123456 |
| SQL cho test JDBC | tester / Tester@2026 (cổng 14330) |
