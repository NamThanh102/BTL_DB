-- Sample data for Cinema Booking System
-- Run this after creating the schema from sql.txt

USE QuanLyBanVeOnline;

-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS=0;

-- Insert Ban Quan Ly (Manager)
-- Password for all: Admin@123 (plain text for now - will be hashed on first login)
INSERT INTO BanQuanLy (idBanQuanLy, TaiKhoan, MatKhau, HoTen, NgaySinh, SĐT, Email, VaiTro) VALUES
('QL00000000000000001', 'admin001', 'Admin@123', 'Nguyễn Văn An', '1985-05-15', '0901234567', 'admin@cinema.com', 'QUANLY'),
('QL00000000000000002', 'manager001', 'Admin@123', 'Trần Thị Bình', '1987-08-20', '0901234568', 'manager@cinema.com', 'QUANLY');

-- Insert Nhan Vien (Staff)
-- Password for all: Staff@123 (plain text for now - will be hashed on first login)
INSERT INTO NhanVien (idNhanVien, TaiKhoan, MatKhau, HoTen, SĐT, Email, NgayBatDau, VaiTro, TrangThai, BanQuanLy_idBanQuanLy) VALUES
('NV00000000000000001', 'staff001', 'Staff@123', 'Lê Văn Cường', '0912345678', 'staff001@cinema.com', '2023-01-15', 'NHANVIEN', 'DANGLAM', 'QL00000000000000001'),
('NV00000000000000002', 'staff002', 'Staff@123', 'Phạm Thị Dung', '0912345679', 'staff002@cinema.com', '2023-02-10', 'NHANVIEN', 'DANGLAM', 'QL00000000000000001');

-- Insert Khach Hang (Customers)
-- Password for all: Customer@123 (plain text for now - will be hashed on first login)
INSERT INTO KhachHang (idKhachHang, TaiKhoan, MatKhau, HoTen, NgaySinh, SĐT, Email, VaiTro) VALUES
('KH00000000000000001', 'customer001', 'Customer@123', 'Hoàng Văn Em', '1995-03-10', '0923456789', 'customer001@gmail.com', 'KHACHHANG'),
('KH00000000000000002', 'customer002', 'Customer@123', 'Võ Thị Phương', '1998-07-25', '0923456790', 'customer002@gmail.com', 'KHACHHANG'),
('KH00000000000000003', 'customer003', 'Customer@123', 'Đặng Minh Giang', '2000-11-30', '0923456791', 'customer003@gmail.com', 'KHACHHANG');

-- Insert Ca Lam Viec (Work Shifts)
INSERT INTO CaLamViec (idCaLamViec, NoiDung, GioBatDau, GioKetThuc) VALUES
(1, 'CASANG', '08:00:00', '12:00:00'),
(2, 'CACHIEU', '13:00:00', '17:00:00'),
(3, 'CATOI', '18:00:00', '22:00:00');

-- Insert Lich Cu The (Work Schedule)
INSERT INTO LichCuThe (NgayLamViec, CaLamViec_idCaLamViec, NhanVien_idNhanVien) VALUES
('2024-11-20', 1, 'NV00000000000000001'),
('2024-11-20', 2, 'NV00000000000000002'),
('2024-11-21', 1, 'NV00000000000000002'),
('2024-11-21', 3, 'NV00000000000000001');

-- Insert Phong Chieu (Rooms)
INSERT INTO PhongChieu (idPhongChieu, SucChua, TrangThai) VALUES
(1, 100, 'DANGHOATDONG'),
(2, 80, 'DANGHOATDONG'),
(3, 120, 'DANGHOATDONG'),
(4, 60, 'BAOTRI');

-- Insert Ghe (Seats) for Room 1
INSERT INTO Ghe (TrangThai, PhongChieu_idPhongChieu, Hang, Cot) VALUES
-- Row A (10 seats)
('TOT', 1, 'A', 1), ('TOT', 1, 'A', 2), ('TOT', 1, 'A', 3), ('TOT', 1, 'A', 4), ('TOT', 1, 'A', 5),
('TOT', 1, 'A', 6), ('TOT', 1, 'A', 7), ('TOT', 1, 'A', 8), ('TOT', 1, 'A', 9), ('TOT', 1, 'A', 10),
-- Row B (10 seats)
('TOT', 1, 'B', 1), ('TOT', 1, 'B', 2), ('TOT', 1, 'B', 3), ('TOT', 1, 'B', 4), ('TOT', 1, 'B', 5),
('TOT', 1, 'B', 6), ('TOT', 1, 'B', 7), ('TOT', 1, 'B', 8), ('TOT', 1, 'B', 9), ('TOT', 1, 'B', 10);

-- Insert The Loai (Genres)
INSERT INTO TheLoai (NoiDung) VALUES
('Hành động'),
('Phiêu lưu'),
('Kinh dị'),
('Tình cảm'),
('Hài hước'),
('Khoa học viễn tưởng'),
('Hoạt hình'),
('Tài liệu');

-- Insert Phim (Movies)
INSERT INTO Phim (Ten, NgayPhatHanh, ThoiLuong, NgonNguChinh, NoiDung, BanQuanLy_idBanQuanLy) VALUES
('Avengers: Endgame', '2024-04-26', 181, 'Tiếng Anh', 'Sau sự kiện Infinity War, các siêu anh hùng tập hợp lại một lần nữa để đảo ngược hành động của Thanos.', 'QL00000000000000001'),
('Parasite', '2024-05-30', 132, 'Tiếng Hàn', 'Câu chuyện về sự xâm nhập của một gia đình nghèo vào cuộc sống của một gia đình giàu có.', 'QL00000000000000001'),
('The Lion King', '2024-07-19', 118, 'Tiếng Anh', 'Simba, một chú sư tử trẻ, phải lấy lại vị trí chính đáng của mình với tư cách là vua của Pride Lands.', 'QL00000000000000001'),
('Joker', '2024-10-04', 122, 'Tiếng Anh', 'Một câu chuyện gốc về nhân vật phản diện nổi tiếng nhất của DC Comics.', 'QL00000000000000001'),
('Frozen II', '2024-11-22', 103, 'Tiếng Anh', 'Elsa và Anna bắt đầu một hành trình mạo hiểm đến một vùng đất cổ xưa.', 'QL00000000000000001');

-- Insert TheLoai_has_Phim (Movie Genres)
INSERT INTO TheLoai_has_Phim (TheLoai_idTheLoai, Phim_idPhim) VALUES
(1, 1), (2, 1), (6, 1),  -- Avengers: Action, Adventure, Sci-Fi
(4, 2), (5, 2),          -- Parasite: Drama, Comedy
(2, 3), (7, 3),          -- Lion King: Adventure, Animation
(1, 4), (4, 4),          -- Joker: Action, Drama
(2, 5), (7, 5), (5, 5);  -- Frozen II: Adventure, Animation, Comedy

-- Insert Suat Chieu (Showtimes)
INSERT INTO SuatChieu (GiaVe, ThoiGianBatDau, ThoiGianKetThuc, PhongChieu_idPhongChieu, Phim_idPhim, BanQuanLy_idBanQuanLy) VALUES
-- Avengers
(80000, '2024-11-25 09:00:00', '2024-11-25 12:01:00', 1, 1, 'QL00000000000000001'),
(90000, '2024-11-25 14:00:00', '2024-11-25 17:01:00', 1, 1, 'QL00000000000000001'),
(100000, '2024-11-25 19:00:00', '2024-11-25 22:01:00', 1, 1, 'QL00000000000000001'),
-- Parasite
(70000, '2024-11-25 10:00:00', '2024-11-25 12:12:00', 2, 2, 'QL00000000000000001'),
(80000, '2024-11-25 15:00:00', '2024-11-25 17:12:00', 2, 2, 'QL00000000000000001'),
-- Lion King
(75000, '2024-11-26 09:30:00', '2024-11-26 11:28:00', 3, 3, 'QL00000000000000001'),
(85000, '2024-11-26 14:30:00', '2024-11-26 16:28:00', 3, 3, 'QL00000000000000001');

-- Insert Phuong Thuc Thanh Toan (Payment Methods)
INSERT INTO PhuongThucThanhToan (NoiDung) VALUES
('Tiền mặt'),
('Thẻ ngân hàng'),
('Ví điện tử'),
('Visa/Mastercard');

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS=1;

-- Show summary
SELECT 'Đã thêm dữ liệu mẫu thành công!' as Message;
SELECT 'Ban Quan Ly' as Loai, COUNT(*) as SoLuong FROM BanQuanLy
UNION ALL
SELECT 'Nhan Vien', COUNT(*) FROM NhanVien
UNION ALL
SELECT 'Khach Hang', COUNT(*) FROM KhachHang
UNION ALL
SELECT 'Phim', COUNT(*) FROM Phim
UNION ALL
SELECT 'Suat Chieu', COUNT(*) FROM SuatChieu
UNION ALL
SELECT 'Phong Chieu', COUNT(*) FROM PhongChieu
UNION ALL
SELECT 'Ghe', COUNT(*) FROM Ghe;
