-- Du lieu mau cho CSDL ltm_btl (MySQL 8.x)
-- Cach dung:
-- 1) Chay truoc file database/schema.sql
-- 2) Chay file nay de nap du lieu mau

USE ltm_btl;

DELETE FROM nhan_vien;
DELETE FROM phong_ban;

INSERT INTO phong_ban (ma_pb, ten_pb, mo_ta) VALUES
('PB001', 'Phong Ky Thuat', 'Phu trach phat trien va van hanh he thong'),
('PB002', 'Phong Nhan Su', 'Tuyen dung, dao tao va quan ly nhan su'),
('PB003', 'Phong Ke Toan', 'Quan ly thu chi, so sach va bao cao tai chinh'),
('PB004', 'Phong Kinh Doanh', 'Tim kiem khach hang va mo rong thi truong'),
('PB005', 'Phong Marketing', 'Truyen thong thuong hieu va chien dich quang ba');

INSERT INTO nhan_vien (ma_nv, ten_nv, ngay_sinh, que_quan, ma_pb) VALUES
('NV001', 'Nguyen Van An', '1998-03-12', 'Ha Noi', 'PB001'),
('NV002', 'Tran Thi Bich', '1997-07-25', 'Hai Phong', 'PB001'),
('NV003', 'Le Quang Huy', '1996-11-08', 'Nam Dinh', 'PB002'),
('NV004', 'Pham Thu Ha', '1999-01-19', 'Thai Binh', 'PB002'),
('NV005', 'Do Minh Khang', '1995-05-30', 'Da Nang', 'PB003'),
('NV006', 'Vu Ngoc Mai', '1998-09-14', 'Nghe An', 'PB003'),
('NV007', 'Bui Tuan Kiet', '1997-12-03', 'Thanh Hoa', 'PB004'),
('NV008', 'Dang Ngoc Linh', '2000-04-27', 'Ninh Binh', 'PB004'),
('NV009', 'Hoang Gia Bao', '1996-08-16', 'Quang Ninh', 'PB005'),
('NV010', 'Phan My Duyen', '1999-06-09', 'Hue', 'PB005');
