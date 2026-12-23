-- =============================================================
-- Khoi phuc CSDL SausageShopDB ve ban goc truoc khi chay test
-- Tac gia: Lan LTT - 22304745 - Kiem thu phan mem IT207DL01
-- Dang nhap SSMS bang Windows Authentication (quyen sysadmin)
-- Sua duong dan @file neu dat file .bak o thu muc khac
-- =============================================================
USE master;
GO
DECLARE @file NVARCHAR(400) = N'D:\SausageShop_Database\SausageShopDB_Goc_20261217.bak';

-- Neu CSDL da ton tai thi ngat cac ket noi dang mo
IF DB_ID(N'SausageShopDB') IS NOT NULL
    ALTER DATABASE SausageShopDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;

-- Xem ten logical file trong ban sao luu (dung khi can MOVE sang thu muc khac)
RESTORE FILELISTONLY FROM DISK = @file;

-- Khoi phuc (REPLACE: ghi de CSDL hien tai)
RESTORE DATABASE SausageShopDB FROM DISK = @file WITH REPLACE;

ALTER DATABASE SausageShopDB SET MULTI_USER;
GO

-- Tao lai login tester (dung cho test JDBC, cong 14330) neu may chua co
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'tester')
    CREATE LOGIN tester WITH PASSWORD = N'Tester@2026', CHECK_POLICY = OFF;
GO
USE SausageShopDB;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'tester')
    ALTER USER tester WITH LOGIN = tester;
ELSE
    CREATE USER tester FOR LOGIN tester;
ALTER ROLE db_datareader ADD MEMBER tester;
ALTER ROLE db_datawriter ADD MEMBER tester;
GRANT EXECUTE TO tester;
GO

-- Kiem tra du lieu goc: phai ra 50 / 10 / 4
SELECT (SELECT COUNT(*) FROM Products WHERE IsActive = 1) AS SanPhamDangBan,
       (SELECT COUNT(*) FROM Orders) AS DonHang,
       (SELECT COUNT(*) FROM Users WHERE Role = 0) AS KhachHang;
GO
