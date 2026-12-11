-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th10 16, 2025 lúc 01:52 PM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `shosestore`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `categories`
--

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `categories`
--

INSERT INTO `categories` (`id`, `name`) VALUES
(1, 'Nike'),
(2, 'adidas'),
(3, 'ASICS'),
(4, 'Puma'),
(5, 'Reebok'),
(6, 'LACOSTE'),
(7, 'Skechers'),
(8, 'Mizuno'),
(9, 'New Balance');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `customers`
--

CREATE TABLE `customers` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `email` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `customers`
--

INSERT INTO `customers` (`id`, `name`, `phone`, `email`) VALUES
(1, 'Walk in customer', '0000000000', 'null@gmail.com'),
(2, 'Ha Thi Thu H', '0987654327', '777@gmail.com'),
(3, 'Teo Van I', '0987654328', '888@gmail.com'),
(4, 'Hoang Van K', '0987654329', '999@gmail.com'),
(5, 'Vo Chung Thang', '0987654330', '1000@gmail.com'),
(6, 'Truong Gia Thanh', '0987654331', '1111@gmail.com'),
(7, 'Nguyen Anh Danh', '0987654332', '2222@gmail.com'),
(8, 'Hoang Gia Bao', '0987654333', '3333@gmail.com'),
(9, 'Ho Quoc Cuong', '0987654334', '4444@gmail.com'),
(10, 'Van Pham Tuan Cat', '0987654335', '5555@gmail.com');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `discounts`
--

CREATE TABLE `discounts` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `discount_percentage` int(11) DEFAULT NULL,
  `start_day` datetime NOT NULL DEFAULT current_timestamp(),
  `end_day` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `discounts`
--

INSERT INTO `discounts` (`id`, `name`, `discount_percentage`, `start_day`, `end_day`) VALUES
(1, 'Giảm giá cực sốc ngày thành lập cửa hàng', 20, '2025-11-16 00:00:00', '2025-11-23 00:00:00'),
(2, 'Giảm giá chúc mừng ngày Tết Dương Lịch', 30, '2025-11-16 00:00:00', '2025-11-18 00:00:00'),
(3, 'Giảm giá chúc mừng ngày Tết Nguyên Đán', 10, '2025-11-16 00:00:00', '2025-11-23 00:00:00'),
(4, 'Giảm giá ngày Giỗ Tổ Hùng Vương', 10, '2025-11-16 00:00:00', '2025-11-18 00:00:00'),
(5, 'Giảm giá đêm trung thu', 10, '2025-11-16 00:00:00', '2025-11-17 00:00:00'),
(6, 'Giảm giá cực sốc ngày Quốc tế Lao động', 10, '2025-11-16 00:00:00', '2025-11-17 00:00:00'),
(7, 'Giảm giá cực sốc ngày Quốc Khánh', 40, '2025-11-16 00:00:00', '2025-11-18 00:00:00'),
(8, 'Giảm giá cực sốc Black Friday', 20, '2025-11-16 00:00:00', '2025-11-17 00:00:00'),
(9, 'Giảm giá Halloween', 5, '2025-11-16 00:00:00', '2025-11-17 00:00:00'),
(10, 'Giảm giá ngày giáng sinh', 5, '2025-11-16 00:00:00', '2025-11-17 00:00:00');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `discount_items`
--

CREATE TABLE `discount_items` (
  `id` int(11) NOT NULL,
  `category_id` int(11) NOT NULL,
  `discount_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `discount_items`
--

INSERT INTO `discount_items` (`id`, `category_id`, `discount_id`) VALUES
(1, 1, 1),
(2, 9, 4),
(3, 9, 5),
(4, 6, 8),
(5, 2, 2),
(6, 9, 6),
(7, 7, 10),
(8, 3, 8),
(9, 4, 5),
(10, 3, 7);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `imports`
--

CREATE TABLE `imports` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `import_date` datetime NOT NULL DEFAULT current_timestamp(),
  `total_price` double DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `imports`
--

INSERT INTO `imports` (`id`, `user_id`, `import_date`, `total_price`) VALUES
(1, 4, '2023-10-13 13:30:00', 255000000),
(2, 5, '2023-10-13 14:30:00', 339150000),
(3, 4, '2023-10-13 15:30:00', 297500000),
(4, 6, '2023-10-13 16:30:00', 382500000),
(5, 4, '2023-10-13 17:30:00', 467500000),
(6, 7, '2023-10-14 07:00:00', 340000000),
(7, 8, '2023-10-14 13:00:00', 382500000),
(8, 10, '2023-10-14 16:30:00', 276250000),
(9, 9, '2023-10-14 18:00:00', 212500000),
(10, 1, '2025-11-16 19:18:31', 50000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `import_items`
--

CREATE TABLE `import_items` (
  `id` int(11) NOT NULL,
  `import_id` int(11) DEFAULT NULL,
  `product_id` int(11) DEFAULT NULL,
  `size_id` int(11) DEFAULT NULL,
  `quantity` int(11) DEFAULT NULL,
  `price` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `import_items`
--

INSERT INTO `import_items` (`id`, `import_id`, `product_id`, `size_id`, `quantity`, `price`) VALUES
(1, 1, 1, 1, 50, 300000),
(2, 1, 2, 1, 50, 300000),
(3, 1, 3, 1, 50, 300000),
(4, 1, 4, 1, 50, 300000),
(5, 1, 5, 1, 50, 300000),
(6, 1, 6, 1, 50, 300000),
(7, 1, 7, 1, 50, 300000),
(8, 1, 8, 1, 50, 300000),
(9, 1, 9, 1, 50, 300000),
(10, 1, 10, 2, 50, 300000),
(11, 1, 11, 2, 50, 300000),
(12, 1, 12, 2, 50, 300000),
(13, 1, 13, 2, 50, 300000),
(14, 1, 14, 2, 50, 300000),
(15, 1, 15, 2, 50, 300000),
(16, 1, 16, 2, 50, 300000),
(17, 1, 17, 2, 50, 300000),
(18, 2, 18, 2, 50, 399000),
(19, 2, 19, 2, 50, 399000),
(20, 2, 20, 2, 50, 399000),
(21, 2, 21, 2, 50, 399000),
(22, 2, 22, 2, 50, 399000),
(23, 2, 23, 2, 50, 399000),
(24, 2, 24, 2, 50, 399000),
(25, 2, 25, 2, 50, 399000),
(26, 2, 26, 2, 50, 399000),
(27, 2, 27, 2, 50, 399000),
(28, 2, 28, 2, 50, 399000),
(29, 2, 29, 2, 50, 399000),
(30, 2, 30, 2, 50, 399000),
(31, 2, 31, 2, 50, 399000),
(32, 2, 32, 2, 50, 399000),
(33, 2, 33, 2, 50, 399000),
(34, 2, 34, 2, 50, 399000),
(35, 3, 35, 2, 50, 350000),
(36, 3, 36, 2, 50, 350000),
(37, 3, 37, 2, 50, 350000),
(38, 3, 38, 2, 50, 350000),
(39, 3, 39, 2, 50, 350000),
(40, 3, 40, 2, 50, 350000),
(41, 3, 41, 2, 50, 350000),
(42, 3, 42, 2, 50, 350000),
(43, 3, 43, 2, 50, 350000),
(44, 3, 44, 2, 50, 350000),
(45, 3, 45, 3, 50, 350000),
(46, 3, 46, 3, 50, 350000),
(47, 3, 47, 3, 50, 350000),
(48, 3, 48, 3, 50, 350000),
(49, 3, 49, 3, 50, 350000),
(50, 3, 50, 3, 50, 350000),
(51, 3, 51, 3, 50, 350000),
(52, 4, 52, 3, 50, 450000),
(53, 4, 53, 3, 50, 450000),
(54, 4, 54, 3, 50, 450000),
(55, 4, 55, 3, 50, 450000),
(56, 4, 56, 3, 50, 450000),
(57, 4, 57, 3, 50, 450000),
(58, 4, 58, 3, 50, 450000),
(59, 4, 59, 3, 50, 450000),
(60, 4, 60, 3, 50, 450000),
(61, 4, 61, 3, 50, 450000),
(62, 4, 62, 3, 50, 450000),
(63, 4, 63, 3, 50, 450000),
(64, 4, 64, 3, 50, 450000),
(65, 4, 65, 3, 50, 450000),
(66, 4, 66, 3, 50, 450000),
(67, 4, 67, 3, 50, 450000),
(68, 4, 68, 3, 50, 450000),
(69, 5, 69, 3, 50, 550000),
(70, 5, 69, 3, 50, 550000),
(71, 5, 70, 3, 50, 550000),
(72, 5, 71, 3, 50, 550000),
(73, 5, 72, 3, 50, 550000),
(74, 5, 73, 3, 50, 550000),
(75, 5, 74, 3, 50, 550000),
(76, 5, 75, 3, 50, 550000),
(77, 5, 76, 3, 50, 550000),
(78, 5, 77, 3, 50, 550000),
(79, 5, 78, 3, 50, 550000),
(80, 5, 79, 3, 50, 550000),
(81, 5, 80, 3, 50, 550000),
(82, 5, 81, 3, 50, 550000),
(83, 5, 82, 3, 50, 550000),
(84, 5, 83, 3, 50, 550000),
(85, 5, 84, 3, 50, 550000),
(86, 5, 85, 3, 50, 550000),
(87, 6, 86, 3, 50, 400000),
(88, 6, 87, 3, 50, 400000),
(89, 6, 88, 3, 50, 400000),
(90, 6, 89, 3, 50, 400000),
(91, 6, 90, 3, 50, 400000),
(92, 6, 91, 3, 50, 400000),
(93, 6, 92, 3, 50, 400000),
(94, 6, 93, 3, 50, 400000),
(95, 6, 94, 3, 50, 400000),
(96, 6, 95, 3, 50, 400000),
(97, 6, 96, 3, 50, 400000),
(98, 6, 97, 3, 50, 400000),
(99, 6, 98, 3, 50, 400000),
(100, 6, 99, 3, 50, 400000),
(101, 6, 100, 3, 50, 400000),
(102, 6, 101, 3, 50, 400000),
(103, 6, 102, 3, 50, 400000),
(104, 7, 103, 3, 50, 450000),
(105, 7, 104, 3, 50, 450000),
(106, 7, 105, 3, 50, 450000),
(107, 7, 106, 3, 50, 450000),
(108, 7, 107, 3, 50, 450000),
(109, 7, 108, 5, 50, 450000),
(110, 7, 109, 5, 50, 450000),
(111, 7, 110, 5, 50, 450000),
(112, 7, 111, 5, 50, 450000),
(113, 7, 112, 5, 50, 450000),
(114, 7, 113, 5, 50, 450000),
(115, 7, 114, 5, 50, 450000),
(116, 7, 115, 5, 50, 450000),
(117, 7, 116, 5, 50, 450000),
(118, 7, 117, 5, 50, 450000),
(119, 7, 118, 5, 50, 450000),
(120, 7, 119, 5, 50, 450000),
(121, 8, 120, 5, 50, 325000),
(122, 8, 121, 5, 50, 325000),
(123, 8, 122, 5, 50, 325000),
(124, 8, 123, 5, 50, 325000),
(125, 8, 124, 5, 50, 325000),
(126, 8, 125, 5, 50, 325000),
(127, 8, 126, 5, 50, 325000),
(128, 8, 127, 5, 50, 325000),
(129, 8, 128, 5, 50, 325000),
(130, 8, 129, 5, 50, 325000),
(131, 8, 130, 5, 50, 325000),
(132, 8, 131, 5, 50, 325000),
(133, 8, 132, 5, 50, 325000),
(134, 8, 133, 5, 50, 325000),
(135, 8, 134, 5, 50, 325000),
(136, 8, 135, 5, 50, 325000),
(137, 8, 136, 5, 50, 325000),
(138, 9, 137, 5, 50, 250000),
(139, 9, 138, 5, 50, 250000),
(140, 9, 139, 5, 50, 250000),
(141, 9, 140, 5, 50, 250000),
(142, 9, 141, 5, 50, 250000),
(143, 9, 142, 5, 50, 250000),
(144, 9, 143, 5, 50, 250000),
(145, 9, 144, 5, 50, 250000),
(146, 9, 145, 5, 50, 250000),
(147, 9, 146, 5, 50, 250000),
(148, 9, 147, 5, 50, 250000),
(149, 9, 148, 5, 50, 250000),
(150, 9, 149, 5, 50, 250000),
(151, 9, 150, 5, 50, 250000),
(152, 9, 151, 5, 50, 250000),
(153, 9, 152, 5, 50, 250000),
(154, 9, 153, 5, 50, 250000),
(155, 9, 154, 5, 50, 250000),
(156, 9, 155, 5, 50, 250000),
(157, 9, 156, 5, 50, 250000),
(158, 9, 157, 5, 50, 250000),
(159, 9, 158, 5, 50, 250000),
(160, 9, 159, 5, 50, 250000),
(161, 9, 160, 5, 50, 250000),
(162, 9, 161, 5, 50, 250000),
(163, 9, 162, 5, 50, 250000),
(164, 9, 163, 5, 50, 250000),
(165, 9, 164, 5, 50, 250000),
(166, 9, 165, 5, 50, 250000),
(167, 9, 166, 5, 50, 250000),
(168, 9, 167, 5, 50, 250000),
(169, 9, 168, 5, 50, 250000),
(170, 9, 169, 5, 50, 250000),
(171, 10, 170, 1, 1, 10000),
(172, 10, 170, 2, 1, 10000),
(173, 10, 170, 3, 1, 10000),
(174, 10, 170, 4, 1, 10000),
(175, 10, 170, 5, 1, 10000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `orders`
--

CREATE TABLE `orders` (
  `id` int(11) NOT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL,
  `order_date` datetime NOT NULL DEFAULT current_timestamp(),
  `total_amount` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `orders`
--

INSERT INTO `orders` (`id`, `customer_id`, `user_id`, `order_date`, `total_amount`) VALUES
(1, 1, 3, '2023-10-15 00:00:00', 500000),
(2, 2, 4, '2023-10-16 00:00:00', 1200000),
(3, 3, 5, '2023-10-17 00:00:00', 550000),
(4, 4, 6, '2023-10-18 00:00:00', 1198000),
(5, 5, 7, '2023-10-19 00:00:00', 700000),
(6, 6, 8, '2023-10-20 00:00:00', 1000000),
(7, 7, 9, '2023-10-21 00:00:00', 500000),
(8, 8, 3, '2023-10-22 00:00:00', 1200000),
(9, 9, 4, '2023-10-23 00:00:00', 600000),
(10, 10, 5, '2023-10-24 00:00:00', 1300000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `order_items`
--

CREATE TABLE `order_items` (
  `id` int(11) NOT NULL,
  `order_id` int(11) DEFAULT NULL,
  `product_id` int(11) DEFAULT NULL,
  `size_id` int(11) DEFAULT NULL,
  `quantity` int(11) DEFAULT NULL,
  `price` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `order_items`
--

INSERT INTO `order_items` (`id`, `order_id`, `product_id`, `size_id`, `quantity`, `price`) VALUES
(1, 1, 1, 1, 1, 500000),
(2, 2, 2, 1, 2, 600000),
(3, 3, 3, 2, 1, 550000),
(4, 4, 4, 3, 2, 599000),
(5, 5, 5, 1, 1, 700000),
(6, 6, 6, 2, 2, 500000),
(7, 7, 7, 3, 1, 500000),
(8, 8, 8, 1, 2, 600000),
(9, 9, 9, 2, 1, 600000),
(10, 10, 10, 3, 2, 650000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `payments`
--

CREATE TABLE `payments` (
  `id` int(11) NOT NULL,
  `order_id` int(11) DEFAULT NULL,
  `method_id` int(11) DEFAULT NULL,
  `payment_date` datetime NOT NULL DEFAULT current_timestamp(),
  `total_price` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `payments`
--

INSERT INTO `payments` (`id`, `order_id`, `method_id`, `payment_date`, `total_price`) VALUES
(1, 1, 2, '2023-10-15 00:00:00', 5000000),
(2, 2, 1, '2023-10-16 00:00:00', 1200000),
(3, 3, 1, '2023-10-17 00:00:00', 550000),
(4, 4, 2, '2023-10-18 00:00:00', 1198000),
(5, 5, 1, '2023-10-19 00:00:00', 700000),
(6, 6, 2, '2023-10-20 00:00:00', 1000000),
(7, 7, 1, '2023-10-21 00:00:00', 500000),
(8, 8, 2, '2023-10-22 00:00:00', 1200000),
(9, 9, 1, '2023-10-23 00:00:00', 600000),
(10, 10, 2, '2023-10-24 00:00:00', 1300000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `payment_methods`
--

CREATE TABLE `payment_methods` (
  `id` int(11) NOT NULL,
  `method_name` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `payment_methods`
--

INSERT INTO `payment_methods` (`id`, `method_name`) VALUES
(1, 'Thanh toán tiền mặt'),
(2, 'Thanh toán chuyển khoản');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `permissions`
--

CREATE TABLE `permissions` (
  `id` int(11) NOT NULL,
  `name` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `permissions`
--

INSERT INTO `permissions` (`id`, `name`) VALUES
(1, 'Quản Lý Sản Phẩm '),
(2, 'Quản Lý Kho Hàng'),
(3, 'Quản Lý Hóa Đơn'),
(4, 'Quản Lý Nhân Viên'),
(5, 'Quản Lý Khách Hàng'),
(6, 'Thống Kê Doanh Số'),
(7, 'Quản Lý Phân Quyền');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `points`
--

CREATE TABLE `points` (
  `id` int(11) NOT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `points_earned` int(11) NOT NULL DEFAULT 0,
  `points_used` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `points`
--

INSERT INTO `points` (`id`, `customer_id`, `points_earned`, `points_used`) VALUES
(1, 1, 65, 10),
(2, 2, 90, 0),
(3, 3, 120, 20),
(4, 4, 155, 15),
(5, 5, 75, 30),
(6, 6, 225, 50),
(7, 7, 350, 24),
(8, 8, 250, 31),
(9, 9, 300, 56),
(10, 10, 275, 60);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `point_transactions`
--

CREATE TABLE `point_transactions` (
  `id` int(11) NOT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `transaction_date` datetime NOT NULL DEFAULT current_timestamp(),
  `points_earned` int(11) NOT NULL DEFAULT 0,
  `points_used` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `point_transactions`
--

INSERT INTO `point_transactions` (`id`, `customer_id`, `transaction_date`, `points_earned`, `points_used`) VALUES
(1, 1, '2023-10-15 00:00:00', 65, 10),
(2, 2, '2023-10-16 00:00:00', 90, 0),
(3, 3, '2023-10-17 00:00:00', 120, 20),
(4, 4, '2023-10-18 00:00:00', 155, 15),
(5, 5, '2023-10-19 00:00:00', 75, 30),
(6, 6, '2023-10-20 00:00:00', 225, 50),
(7, 7, '2023-10-21 00:00:00', 350, 24),
(8, 8, '2023-10-22 00:00:00', 250, 31),
(9, 9, '2023-10-23 00:00:00', 300, 56),
(10, 10, '2023-10-24 00:00:00', 275, 60);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `products`
--

CREATE TABLE `products` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `category_id` int(11) NOT NULL,
  `image` longtext NOT NULL,
  `gender` int(11) NOT NULL,
  `price` double NOT NULL,
  `status` int(11) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `products`
--

INSERT INTO `products` (`id`, `name`, `category_id`, `image`, `gender`, `price`, `status`) VALUES
(1, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloA.png', 1, 500000, 1),
(2, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloB.png', 1, 600000, 1),
(3, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloC.png', 1, 550000, 1),
(4, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloD.png', 1, 599000, 1),
(5, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloE.png', 1, 700000, 1),
(6, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloF.png', 1, 500000, 1),
(7, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloG.png', 1, 500000, 1),
(8, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloH.png', 1, 600000, 1),
(9, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloI.png', 1, 600000, 1),
(10, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nam/Polo/AoPoloJ.png', 1, 650000, 1),
(11, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtA.png', 1, 600000, 1),
(12, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtB.png', 1, 800000, 1),
(13, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtC.png', 1, 750000, 1),
(14, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtD.png', 1, 699000, 1),
(15, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtE.png', 1, 800000, 1),
(16, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtF.png', 1, 600000, 1),
(17, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtG.png', 1, 600000, 1),
(18, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtH.png', 1, 700000, 1),
(19, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtI.png', 1, 700000, 1),
(20, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nam/Shirt/AoShirtJ.png', 1, 750000, 1),
(21, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeA.png', 1, 500000, 1),
(22, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeB.png', 1, 600000, 1),
(23, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeC.png', 1, 550000, 1),
(24, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeD.png', 1, 599000, 1),
(25, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeE.png', 1, 700000, 1),
(26, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeF.png', 1, 500000, 1),
(27, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeG.png', 1, 500000, 1),
(28, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeH.png', 1, 600000, 1),
(29, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeI.png', 1, 600000, 1),
(30, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nam/Tee/AoTeeJ.png', 1, 650000, 1),
(31, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieA.png', 1, 500000, 1),
(32, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieB.png', 1, 600000, 1),
(33, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieC.png', 1, 550000, 1),
(34, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieD.png', 1, 599000, 1),
(35, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieE.png', 1, 700000, 1),
(36, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieF.png', 1, 500000, 1),
(37, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieG.png', 1, 500000, 1),
(38, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieH.png', 1, 600000, 1),
(39, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieI.png', 1, 600000, 1),
(40, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nam/Hoodie/AoHoodieJ.png', 1, 650000, 1),
(41, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketA.png', 1, 500000, 1),
(42, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketB.png', 1, 600000, 1),
(43, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketC.png', 1, 550000, 1),
(44, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketD.png', 1, 599000, 1),
(45, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketE.png', 1, 700000, 1),
(46, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketF.png', 1, 500000, 1),
(47, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketG.png', 1, 500000, 1),
(48, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketH.png', 1, 600000, 1),
(49, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketI.png', 1, 600000, 1),
(50, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nam/Jacket/AoJacketJ.png', 1, 650000, 1),
(51, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanA.png', 1, 500000, 1),
(52, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanB.png', 1, 600000, 1),
(53, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanC.png', 1, 550000, 1),
(54, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanD.png', 1, 599000, 1),
(55, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanE.png', 1, 700000, 1),
(56, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanF.png', 1, 500000, 1),
(57, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanG.png', 1, 500000, 1),
(58, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanH.png', 1, 600000, 1),
(59, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanI.png', 1, 600000, 1),
(60, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nam/Jean/QuanJeanJ.png', 1, 650000, 1),
(61, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiA.png', 1, 500000, 1),
(62, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiB.png', 1, 600000, 1),
(63, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiC.png', 1, 550000, 1),
(64, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiD.png', 1, 599000, 1),
(65, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiE.png', 1, 700000, 1),
(66, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiF.png', 1, 500000, 1),
(67, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiG.png', 1, 500000, 1),
(68, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiH.png', 1, 600000, 1),
(69, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiI.png', 1, 600000, 1),
(70, 'Skechers VERSED Winterboots', 7, './src/main/java/config/image/quan/Nam/LongPant/QuanDaiJ.png', 1, 650000, 1),
(71, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortA.png', 1, 500000, 1),
(72, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortB.png', 1, 600000, 1),
(73, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortC.png', 1, 550000, 1),
(74, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortD.png', 1, 599000, 1),
(75, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortE.png', 1, 700000, 1),
(76, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortF.png', 1, 500000, 1),
(77, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortG.png', 1, 500000, 1),
(78, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortH.png', 1, 600000, 1),
(79, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortI.png', 1, 500000, 1),
(80, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nam/Short/QuanShortJ.png', 1, 500000, 1),
(81, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayA.png', 1, 500000, 1),
(82, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayB.png', 1, 600000, 1),
(83, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayC.png', 1, 550000, 1),
(84, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayD.png', 1, 599000, 1),
(85, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayE.png', 1, 700000, 1),
(86, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayF.png', 1, 500000, 1),
(87, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayG.png', 1, 500000, 1),
(88, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayH.png', 1, 600000, 1),
(89, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayI.png', 1, 600000, 1),
(90, 'New Balance 530', 9, './src/main/java/config/image/quan/Nam/Trouser/QuanTayJ.png', 1, 650000, 1),
(91, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloA.png', 0, 450000, 1),
(92, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloB.png', 0, 300000, 1),
(93, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloC.png', 0, 300000, 1),
(94, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloD.png', 0, 400000, 1),
(95, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloE.png', 0, 300000, 1),
(96, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloF.png', 0, 295000, 1),
(97, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloG.png', 0, 450000, 1),
(98, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloH.png', 0, 360000, 1),
(99, 'Nike Air Max 1 Premium', 1, './src/main/java/config/image/Ao/Nu/Polo/AoPoloJ.png', 0, 360000, 1),
(100, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieA.png', 0, 690000, 1),
(101, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieB.png', 0, 460000, 1),
(102, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieC.png', 0, 590000, 1),
(103, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieD.png', 0, 690000, 1),
(104, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieE.png', 0, 690000, 1),
(105, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieF.png', 0, 690000, 1),
(106, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieG.png', 0, 460000, 1),
(107, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieH.png', 0, 690000, 1),
(108, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieJ.png', 0, 690000, 1),
(109, 'Puma VIKKY STAR SD Sneaker', 4, './src/main/java/config/image/Ao/Nu/Hoodie/AoHoodieK.png', 0, 690000, 1),
(110, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketA.png', 0, 325000, 1),
(111, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketB.png', 0, 210000, 1),
(112, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketG.png', 0, 690000, 1),
(113, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketH.png', 0, 690000, 1),
(114, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketJ.png', 0, 690000, 1),
(115, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketC.png', 0, 220000, 1),
(116, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketD.png', 0, 690000, 1),
(117, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketE.png', 0, 690000, 1),
(118, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketF.png', 0, 310000, 1),
(119, 'Reebok Club C 85', 5, './src/main/java/config/image/Ao/Nu/Jacket/AoJacketK.png', 0, 690000, 1),
(120, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtA.png', 0, 390000, 1),
(121, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtB.png', 0, 490000, 1),
(122, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtC.png', 0, 390000, 1),
(123, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtD.png', 0, 460000, 1),
(124, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtE.png', 0, 460000, 1),
(125, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtF.png', 0, 460000, 1),
(126, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtG.png', 0, 390000, 1),
(127, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtH.png', 0, 390000, 1),
(128, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtJ.png', 0, 490000, 1),
(129, 'adidas Samba OG - Golden Beige', 2, './src/main/java/config/image/Ao/Nu/Shirt/AoShirtK.png', 0, 460000, 1),
(130, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeA.png', 0, 340000, 1),
(131, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeB.png', 0, 340000, 1),
(132, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeC.png', 0, 340000, 1),
(133, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeD.png', 0, 340000, 1),
(134, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeE.png', 0, 340000, 1),
(135, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeF.png', 0, 390000, 1),
(136, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeG.png', 0, 380000, 1),
(137, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeH.png', 0, 340000, 1),
(138, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeJ.png', 0, 430000, 1),
(139, 'ASICS GEL-NYC', 3, './src/main/java/config/image/Ao/Nu/Tee/AoTeeK.png', 0, 430000, 1),
(140, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanA.png', 0, 590000, 1),
(141, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanB.png', 0, 470000, 1),
(142, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanC.png', 0, 430000, 1),
(143, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanD.png', 0, 540000, 1),
(144, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanE.png', 0, 430000, 1),
(145, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanF.png', 0, 580000, 1),
(146, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanG.png', 0, 330000, 1),
(147, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanH.png', 0, 430000, 1),
(148, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanJ.png', 0, 500000, 1),
(149, 'LACOSTE EUROPA PRO', 6, './src/main/java/config/image/quan/Nu/Jean/QuanJeanK.png', 0, 390000, 1),
(150, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortA.png', 0, 220000, 1),
(151, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortB.png', 0, 220000, 1),
(152, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortC.png', 0, 300000, 1),
(153, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortD.png', 0, 390000, 1),
(154, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortE.png', 0, 300000, 1),
(155, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortF.png', 0, 300000, 1),
(156, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortG.png', 0, 300000, 1),
(157, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortH.png', 0, 390000, 1),
(158, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortJ.png', 0, 390000, 1),
(159, 'Mizuno Waitangi II CL', 8, './src/main/java/config/image/quan/Nu/Short/QuanShortK.png', 0, 390000, 1),
(160, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserA.png', 0, 500000, 1),
(161, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserB.png', 0, 500000, 1),
(162, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserC.png', 0, 600000, 1),
(163, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserD.png', 0, 640000, 1),
(164, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserE.png', 0, 630000, 1),
(165, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserF.png', 0, 770000, 1),
(166, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserG.png', 0, 700000, 1),
(167, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserH.png', 0, 500000, 1),
(168, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserJ.png', 0, 590000, 1),
(169, 'New Balance 530', 9, './src/main/java/config/image/quan/Nu/Trouser/QuanTrouserK.png', 0, 500000, 1),
(170, 'Nike 411', 1, 'C:\\Users\\Admin\\Downloads\\giay1.jpg', 0, 150000, 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `roles`
--

CREATE TABLE `roles` (
  `id` int(11) NOT NULL,
  `name` enum('admin','manager','employee') NOT NULL DEFAULT 'employee'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `roles`
--

INSERT INTO `roles` (`id`, `name`) VALUES
(1, 'admin'),
(2, 'manager'),
(3, 'employee');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `role_permissions`
--

CREATE TABLE `role_permissions` (
  `id` int(11) NOT NULL,
  `role_id` int(11) DEFAULT NULL,
  `permission_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `role_permissions`
--

INSERT INTO `role_permissions` (`id`, `role_id`, `permission_id`) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 3),
(4, 1, 4),
(5, 1, 5),
(6, 1, 6),
(7, 1, 7),
(8, 2, 1),
(9, 2, 2),
(10, 2, 3),
(11, 2, 4),
(12, 2, 5),
(13, 3, 1),
(14, 3, 3),
(15, 3, 5);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `sizes`
--

CREATE TABLE `sizes` (
  `id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `sizes`
--

INSERT INTO `sizes` (`id`, `name`) VALUES
(1, 'S'),
(2, 'M'),
(3, 'L'),
(4, 'XL'),
(5, 'XXL');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `size_items`
--

CREATE TABLE `size_items` (
  `id` int(11) NOT NULL,
  `product_id` int(11) DEFAULT NULL,
  `size_id` int(11) DEFAULT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `size_items`
--

INSERT INTO `size_items` (`id`, `product_id`, `size_id`, `quantity`) VALUES
(1, 1, 1, 10),
(2, 1, 2, 10),
(3, 1, 3, 10),
(4, 1, 4, 10),
(5, 1, 5, 10),
(6, 2, 1, 10),
(7, 2, 2, 10),
(8, 2, 3, 10),
(9, 2, 4, 10),
(10, 2, 5, 10),
(11, 3, 1, 10),
(12, 3, 2, 10),
(13, 3, 3, 10),
(14, 3, 4, 10),
(15, 3, 5, 10),
(16, 4, 1, 10),
(17, 4, 2, 10),
(18, 4, 3, 10),
(19, 4, 4, 10),
(20, 4, 5, 10),
(21, 5, 1, 10),
(22, 5, 2, 10),
(23, 5, 3, 10),
(24, 5, 4, 10),
(25, 5, 5, 10),
(26, 6, 1, 10),
(27, 6, 2, 10),
(28, 6, 3, 10),
(29, 6, 4, 10),
(30, 6, 5, 10),
(31, 7, 1, 10),
(32, 7, 2, 10),
(33, 7, 3, 10),
(34, 7, 4, 10),
(35, 7, 5, 10),
(36, 8, 1, 10),
(37, 8, 2, 10),
(38, 8, 3, 10),
(39, 8, 4, 10),
(40, 8, 5, 10),
(41, 9, 1, 10),
(42, 9, 2, 10),
(43, 9, 3, 10),
(44, 9, 4, 10),
(45, 9, 5, 10),
(46, 10, 1, 10),
(47, 10, 2, 10),
(48, 10, 3, 10),
(49, 10, 4, 10),
(50, 10, 5, 10),
(51, 11, 1, 10),
(52, 11, 2, 10),
(53, 11, 3, 10),
(54, 11, 4, 10),
(55, 11, 5, 10),
(56, 12, 1, 10),
(57, 12, 2, 10),
(58, 12, 3, 10),
(59, 12, 4, 10),
(60, 12, 5, 10),
(61, 13, 1, 10),
(62, 13, 2, 10),
(63, 13, 3, 10),
(64, 13, 4, 10),
(65, 13, 5, 10),
(66, 14, 1, 10),
(67, 14, 2, 10),
(68, 14, 3, 10),
(69, 14, 4, 10),
(70, 14, 5, 10),
(71, 15, 1, 10),
(72, 15, 2, 10),
(73, 15, 3, 10),
(74, 15, 4, 10),
(75, 15, 5, 10),
(76, 16, 1, 10),
(77, 16, 2, 10),
(78, 16, 3, 10),
(79, 16, 4, 10),
(80, 16, 5, 10),
(81, 17, 1, 10),
(82, 17, 2, 10),
(83, 17, 3, 10),
(84, 17, 4, 10),
(85, 17, 5, 10),
(86, 18, 1, 10),
(87, 18, 2, 10),
(88, 18, 3, 10),
(89, 18, 4, 10),
(90, 18, 5, 10),
(91, 19, 1, 10),
(92, 19, 2, 10),
(93, 19, 3, 10),
(94, 19, 4, 10),
(95, 19, 5, 10),
(96, 20, 1, 10),
(97, 20, 2, 10),
(98, 20, 3, 10),
(99, 20, 4, 10),
(100, 20, 5, 10),
(101, 21, 1, 10),
(102, 21, 2, 10),
(103, 21, 3, 10),
(104, 21, 4, 10),
(105, 21, 5, 10),
(106, 22, 1, 10),
(107, 22, 2, 10),
(108, 22, 3, 10),
(109, 22, 4, 10),
(110, 22, 5, 10),
(111, 23, 1, 10),
(112, 23, 2, 10),
(113, 23, 3, 10),
(114, 23, 4, 10),
(115, 23, 5, 10),
(116, 24, 1, 10),
(117, 24, 2, 10),
(118, 24, 3, 10),
(119, 24, 4, 10),
(120, 24, 5, 10),
(121, 25, 1, 10),
(122, 25, 2, 10),
(123, 25, 3, 10),
(124, 25, 4, 10),
(125, 25, 5, 10),
(126, 26, 1, 10),
(127, 26, 2, 10),
(128, 26, 3, 10),
(129, 26, 4, 10),
(130, 26, 5, 10),
(131, 27, 1, 10),
(132, 27, 2, 10),
(133, 27, 3, 10),
(134, 27, 4, 10),
(135, 27, 5, 10),
(136, 28, 1, 10),
(137, 28, 2, 10),
(138, 28, 3, 10),
(139, 28, 4, 10),
(140, 28, 5, 10),
(141, 29, 1, 10),
(142, 29, 2, 10),
(143, 29, 3, 10),
(144, 29, 4, 10),
(145, 29, 5, 10),
(146, 30, 1, 10),
(147, 30, 2, 10),
(148, 30, 3, 10),
(149, 30, 4, 10),
(150, 30, 5, 10),
(151, 31, 1, 10),
(152, 31, 2, 10),
(153, 31, 3, 10),
(154, 31, 4, 10),
(155, 31, 5, 10),
(156, 32, 1, 10),
(157, 32, 2, 10),
(158, 32, 3, 10),
(159, 32, 4, 10),
(160, 32, 5, 10),
(161, 33, 1, 10),
(162, 33, 2, 10),
(163, 33, 3, 10),
(164, 33, 4, 10),
(165, 33, 5, 10),
(166, 34, 1, 10),
(167, 34, 2, 10),
(168, 34, 3, 10),
(169, 34, 4, 10),
(170, 34, 5, 10),
(171, 35, 1, 10),
(172, 35, 2, 10),
(173, 35, 3, 10),
(174, 35, 4, 10),
(175, 35, 5, 10),
(176, 36, 1, 10),
(177, 36, 2, 10),
(178, 36, 3, 10),
(179, 36, 4, 10),
(180, 36, 5, 10),
(181, 37, 1, 10),
(182, 37, 2, 10),
(183, 37, 3, 10),
(184, 37, 4, 10),
(185, 37, 5, 10),
(186, 38, 1, 10),
(187, 38, 2, 10),
(188, 38, 3, 10),
(189, 38, 4, 10),
(190, 38, 5, 10),
(191, 39, 1, 10),
(192, 39, 2, 10),
(193, 39, 3, 10),
(194, 39, 4, 10),
(195, 39, 5, 10),
(196, 40, 1, 10),
(197, 40, 2, 10),
(198, 40, 3, 10),
(199, 40, 4, 10),
(200, 40, 5, 10),
(201, 41, 1, 10),
(202, 41, 2, 10),
(203, 41, 3, 10),
(204, 41, 4, 10),
(205, 41, 5, 10),
(206, 42, 1, 10),
(207, 42, 2, 10),
(208, 42, 3, 10),
(209, 42, 4, 10),
(210, 42, 5, 10),
(211, 43, 1, 10),
(212, 43, 2, 10),
(213, 43, 3, 10),
(214, 43, 4, 10),
(215, 43, 5, 10),
(216, 44, 1, 10),
(217, 44, 2, 10),
(218, 44, 3, 10),
(219, 44, 4, 10),
(220, 44, 5, 10),
(221, 45, 1, 10),
(222, 45, 2, 10),
(223, 45, 3, 10),
(224, 45, 4, 10),
(225, 45, 5, 10),
(226, 46, 1, 10),
(227, 46, 2, 10),
(228, 46, 3, 10),
(229, 46, 4, 10),
(230, 46, 5, 10),
(231, 47, 1, 10),
(232, 47, 2, 10),
(233, 47, 3, 10),
(234, 47, 4, 10),
(235, 47, 5, 10),
(236, 48, 1, 10),
(237, 48, 2, 10),
(238, 48, 3, 10),
(239, 48, 4, 10),
(240, 48, 5, 10),
(241, 49, 1, 10),
(242, 49, 2, 10),
(243, 49, 3, 10),
(244, 49, 4, 10),
(245, 49, 5, 10),
(246, 50, 1, 10),
(247, 50, 2, 10),
(248, 50, 3, 10),
(249, 50, 4, 10),
(250, 50, 5, 10),
(251, 51, 1, 10),
(252, 51, 2, 10),
(253, 51, 3, 10),
(254, 51, 4, 10),
(255, 51, 5, 10),
(256, 52, 1, 10),
(257, 52, 2, 10),
(258, 52, 3, 10),
(259, 52, 4, 10),
(260, 52, 5, 10),
(261, 53, 1, 10),
(262, 53, 2, 10),
(263, 53, 3, 10),
(264, 53, 4, 10),
(265, 53, 5, 10),
(266, 54, 1, 10),
(267, 54, 2, 10),
(268, 54, 3, 10),
(269, 54, 4, 10),
(270, 54, 5, 10),
(271, 55, 1, 10),
(272, 55, 2, 10),
(273, 55, 3, 10),
(274, 55, 4, 10),
(275, 55, 5, 10),
(276, 56, 1, 10),
(277, 56, 2, 10),
(278, 56, 3, 10),
(279, 56, 4, 10),
(280, 56, 5, 10),
(281, 57, 1, 10),
(282, 57, 2, 10),
(283, 57, 3, 10),
(284, 57, 4, 10),
(285, 57, 5, 10),
(286, 58, 1, 10),
(287, 58, 2, 10),
(288, 58, 3, 10),
(289, 58, 4, 10),
(290, 58, 5, 10),
(291, 59, 1, 10),
(292, 59, 2, 10),
(293, 59, 3, 10),
(294, 59, 4, 10),
(295, 59, 5, 10),
(296, 60, 1, 10),
(297, 60, 2, 10),
(298, 60, 3, 10),
(299, 60, 4, 10),
(300, 60, 5, 10),
(301, 61, 1, 10),
(302, 61, 2, 10),
(303, 61, 3, 10),
(304, 61, 4, 10),
(305, 61, 5, 10),
(306, 62, 1, 10),
(307, 62, 2, 10),
(308, 62, 3, 10),
(309, 62, 4, 10),
(310, 62, 5, 10),
(311, 63, 1, 10),
(312, 63, 2, 10),
(313, 63, 3, 10),
(314, 63, 4, 10),
(315, 63, 5, 10),
(316, 64, 1, 10),
(317, 64, 2, 10),
(318, 64, 3, 10),
(319, 64, 4, 10),
(320, 64, 5, 10),
(321, 65, 1, 10),
(322, 65, 2, 10),
(323, 65, 3, 10),
(324, 65, 4, 10),
(325, 65, 5, 10),
(326, 66, 1, 10),
(327, 66, 2, 10),
(328, 66, 3, 10),
(329, 66, 4, 10),
(330, 66, 5, 10),
(331, 67, 1, 10),
(332, 67, 2, 10),
(333, 67, 3, 10),
(334, 67, 4, 10),
(335, 67, 5, 10),
(336, 68, 1, 10),
(337, 68, 2, 10),
(338, 68, 3, 10),
(339, 68, 4, 10),
(340, 68, 5, 10),
(341, 69, 1, 10),
(342, 69, 2, 10),
(343, 69, 3, 10),
(344, 69, 4, 10),
(345, 69, 5, 10),
(346, 70, 1, 10),
(347, 70, 2, 10),
(348, 70, 3, 10),
(349, 70, 4, 10),
(350, 70, 5, 10),
(351, 71, 1, 10),
(352, 71, 2, 10),
(353, 71, 3, 10),
(354, 71, 4, 10),
(355, 71, 5, 10),
(356, 72, 1, 10),
(357, 72, 2, 10),
(358, 72, 3, 10),
(359, 72, 4, 10),
(360, 72, 5, 10),
(361, 73, 1, 10),
(362, 73, 2, 10),
(363, 73, 3, 10),
(364, 73, 4, 10),
(365, 73, 5, 10),
(366, 74, 1, 10),
(367, 74, 2, 10),
(368, 74, 3, 10),
(369, 74, 4, 10),
(370, 74, 5, 10),
(371, 75, 1, 10),
(372, 75, 2, 10),
(373, 75, 3, 10),
(374, 75, 4, 10),
(375, 75, 5, 10),
(376, 76, 1, 10),
(377, 76, 2, 10),
(378, 76, 3, 10),
(379, 76, 4, 10),
(380, 76, 5, 10),
(381, 77, 1, 10),
(382, 77, 2, 10),
(383, 77, 3, 10),
(384, 77, 4, 10),
(385, 77, 5, 10),
(386, 78, 1, 10),
(387, 78, 2, 10),
(388, 78, 3, 10),
(389, 78, 4, 10),
(390, 78, 5, 10),
(391, 79, 1, 10),
(392, 79, 2, 10),
(393, 79, 3, 10),
(394, 79, 4, 10),
(395, 79, 5, 10),
(396, 80, 1, 10),
(397, 80, 2, 10),
(398, 80, 3, 10),
(399, 80, 4, 10),
(400, 80, 5, 10),
(401, 81, 1, 10),
(402, 81, 2, 10),
(403, 81, 3, 10),
(404, 81, 4, 10),
(405, 81, 5, 10),
(406, 82, 1, 10),
(407, 82, 2, 10),
(408, 82, 3, 10),
(409, 82, 4, 10),
(410, 82, 5, 10),
(411, 83, 1, 10),
(412, 83, 2, 10),
(413, 83, 3, 10),
(414, 83, 4, 10),
(415, 83, 5, 10),
(416, 84, 1, 10),
(417, 84, 2, 10),
(418, 84, 3, 10),
(419, 84, 4, 10),
(420, 84, 5, 10),
(421, 85, 1, 10),
(422, 85, 2, 10),
(423, 85, 3, 10),
(424, 85, 4, 10),
(425, 85, 5, 10),
(426, 86, 1, 10),
(427, 86, 2, 10),
(428, 86, 3, 10),
(429, 86, 4, 10),
(430, 86, 5, 10),
(431, 87, 1, 10),
(432, 87, 2, 10),
(433, 87, 3, 10),
(434, 87, 4, 10),
(435, 87, 5, 10),
(436, 88, 1, 10),
(437, 88, 2, 10),
(438, 88, 3, 10),
(439, 88, 4, 10),
(440, 88, 5, 10),
(441, 89, 1, 10),
(442, 89, 2, 10),
(443, 89, 3, 10),
(444, 89, 4, 10),
(445, 89, 5, 10),
(446, 90, 1, 10),
(447, 90, 2, 10),
(448, 90, 3, 10),
(449, 90, 4, 10),
(450, 90, 5, 10),
(451, 91, 1, 10),
(452, 91, 2, 10),
(453, 91, 3, 10),
(454, 91, 4, 10),
(455, 91, 5, 10),
(456, 92, 1, 10),
(457, 92, 2, 10),
(458, 92, 3, 10),
(459, 92, 4, 10),
(460, 92, 5, 10),
(461, 93, 1, 10),
(462, 93, 2, 10),
(463, 93, 3, 10),
(464, 93, 4, 10),
(465, 93, 5, 10),
(466, 94, 1, 10),
(467, 94, 2, 10),
(468, 94, 3, 10),
(469, 94, 4, 10),
(470, 94, 5, 10),
(471, 95, 1, 10),
(472, 95, 2, 10),
(473, 95, 3, 10),
(474, 95, 4, 10),
(475, 95, 5, 10),
(476, 96, 1, 10),
(477, 96, 2, 10),
(478, 96, 3, 10),
(479, 96, 4, 10),
(480, 96, 5, 10),
(481, 97, 1, 10),
(482, 97, 2, 10),
(483, 97, 3, 10),
(484, 97, 4, 10),
(485, 97, 5, 10),
(486, 98, 1, 10),
(487, 98, 2, 10),
(488, 98, 3, 10),
(489, 98, 4, 10),
(490, 98, 5, 10),
(491, 99, 1, 10),
(492, 99, 2, 10),
(493, 99, 3, 10),
(494, 99, 4, 10),
(495, 99, 5, 10),
(496, 100, 1, 10),
(497, 100, 2, 10),
(498, 100, 3, 10),
(499, 100, 4, 10),
(500, 100, 5, 10),
(501, 101, 1, 10),
(502, 101, 2, 10),
(503, 101, 3, 10),
(504, 101, 4, 10),
(505, 101, 5, 10),
(506, 102, 1, 10),
(507, 102, 2, 10),
(508, 102, 3, 10),
(509, 102, 4, 10),
(510, 102, 5, 10),
(511, 103, 1, 10),
(512, 103, 2, 10),
(513, 103, 3, 10),
(514, 103, 4, 10),
(515, 103, 5, 10),
(516, 104, 1, 10),
(517, 104, 2, 10),
(518, 104, 3, 10),
(519, 104, 4, 10),
(520, 104, 5, 10),
(521, 105, 1, 10),
(522, 105, 2, 10),
(523, 105, 3, 10),
(524, 105, 4, 10),
(525, 105, 5, 10),
(526, 106, 1, 10),
(527, 106, 2, 10),
(528, 106, 3, 10),
(529, 106, 4, 10),
(530, 106, 5, 10),
(531, 107, 1, 10),
(532, 107, 2, 10),
(533, 107, 3, 10),
(534, 107, 4, 10),
(535, 107, 5, 10),
(536, 108, 1, 10),
(537, 108, 2, 10),
(538, 108, 3, 10),
(539, 108, 4, 10),
(540, 108, 5, 10),
(541, 109, 1, 10),
(542, 109, 2, 10),
(543, 109, 3, 10),
(544, 109, 4, 10),
(545, 109, 5, 10),
(546, 110, 1, 10),
(547, 110, 2, 10),
(548, 110, 3, 10),
(549, 110, 4, 10),
(550, 110, 5, 10),
(551, 111, 1, 10),
(552, 111, 2, 10),
(553, 111, 3, 10),
(554, 111, 4, 10),
(555, 111, 5, 10),
(556, 112, 1, 10),
(557, 112, 2, 10),
(558, 112, 3, 10),
(559, 112, 4, 10),
(560, 112, 5, 10),
(561, 113, 1, 10),
(562, 113, 2, 10),
(563, 113, 3, 10),
(564, 113, 4, 10),
(565, 113, 5, 10),
(566, 114, 1, 10),
(567, 114, 2, 10),
(568, 114, 3, 10),
(569, 114, 4, 10),
(570, 114, 5, 10),
(571, 115, 1, 10),
(572, 115, 2, 10),
(573, 115, 3, 10),
(574, 115, 4, 10),
(575, 115, 5, 10),
(576, 116, 1, 10),
(577, 116, 2, 10),
(578, 116, 3, 10),
(579, 116, 4, 10),
(580, 116, 5, 10),
(581, 117, 1, 10),
(582, 117, 2, 10),
(583, 117, 3, 10),
(584, 117, 4, 10),
(585, 117, 5, 10),
(586, 118, 1, 10),
(587, 118, 2, 10),
(588, 118, 3, 10),
(589, 118, 4, 10),
(590, 118, 5, 10),
(591, 119, 1, 10),
(592, 119, 2, 10),
(593, 119, 3, 10),
(594, 119, 4, 10),
(595, 119, 5, 10),
(596, 120, 1, 10),
(597, 120, 2, 10),
(598, 120, 3, 10),
(599, 120, 4, 10),
(600, 120, 5, 10),
(601, 121, 1, 10),
(602, 121, 2, 10),
(603, 121, 3, 10),
(604, 121, 4, 10),
(605, 121, 5, 10),
(606, 122, 1, 10),
(607, 122, 2, 10),
(608, 122, 3, 10),
(609, 122, 4, 10),
(610, 122, 5, 10),
(611, 123, 1, 10),
(612, 123, 2, 10),
(613, 123, 3, 10),
(614, 123, 4, 10),
(615, 123, 5, 10),
(616, 124, 1, 10),
(617, 124, 2, 10),
(618, 124, 3, 10),
(619, 124, 4, 10),
(620, 124, 5, 10),
(621, 125, 1, 10),
(622, 125, 2, 10),
(623, 125, 3, 10),
(624, 125, 4, 10),
(625, 125, 5, 10),
(626, 126, 1, 10),
(627, 126, 2, 10),
(628, 126, 3, 10),
(629, 126, 4, 10),
(630, 126, 5, 10),
(631, 127, 1, 10),
(632, 127, 2, 10),
(633, 127, 3, 10),
(634, 127, 4, 10),
(635, 127, 5, 10),
(636, 128, 1, 10),
(637, 128, 2, 10),
(638, 128, 3, 10),
(639, 128, 4, 10),
(640, 128, 5, 10),
(641, 129, 1, 10),
(642, 129, 2, 10),
(643, 129, 3, 10),
(644, 129, 4, 10),
(645, 129, 5, 10),
(646, 130, 1, 10),
(647, 130, 2, 10),
(648, 130, 3, 10),
(649, 130, 4, 10),
(650, 130, 5, 10),
(651, 131, 1, 10),
(652, 131, 2, 10),
(653, 131, 3, 10),
(654, 131, 4, 10),
(655, 131, 5, 10),
(656, 132, 1, 10),
(657, 132, 2, 10),
(658, 132, 3, 10),
(659, 132, 4, 10),
(660, 132, 5, 10),
(661, 133, 1, 10),
(662, 133, 2, 10),
(663, 133, 3, 10),
(664, 133, 4, 10),
(665, 133, 5, 10),
(666, 134, 1, 10),
(667, 134, 2, 10),
(668, 134, 3, 10),
(669, 134, 4, 10),
(670, 134, 5, 10),
(671, 135, 1, 10),
(672, 135, 2, 10),
(673, 135, 3, 10),
(674, 135, 4, 10),
(675, 135, 5, 10),
(676, 136, 1, 10),
(677, 136, 2, 10),
(678, 136, 3, 10),
(679, 136, 4, 10),
(680, 136, 5, 10),
(681, 137, 1, 10),
(682, 137, 2, 10),
(683, 137, 3, 10),
(684, 137, 4, 10),
(685, 137, 5, 10),
(686, 138, 1, 10),
(687, 138, 2, 10),
(688, 138, 3, 10),
(689, 138, 4, 10),
(690, 138, 5, 10),
(691, 139, 1, 10),
(692, 139, 2, 10),
(693, 139, 3, 10),
(694, 139, 4, 10),
(695, 139, 5, 10),
(696, 140, 1, 10),
(697, 140, 2, 10),
(698, 140, 3, 10),
(699, 140, 4, 10),
(700, 140, 5, 10),
(701, 141, 1, 10),
(702, 141, 2, 10),
(703, 141, 3, 10),
(704, 141, 4, 10),
(705, 141, 5, 10),
(706, 142, 1, 10),
(707, 142, 2, 10),
(708, 142, 3, 10),
(709, 142, 4, 10),
(710, 142, 5, 10),
(711, 143, 1, 10),
(712, 143, 2, 10),
(713, 143, 3, 10),
(714, 143, 4, 10),
(715, 143, 5, 10),
(716, 144, 1, 10),
(717, 144, 2, 10),
(718, 144, 3, 10),
(719, 144, 4, 10),
(720, 144, 5, 10),
(721, 145, 1, 10),
(722, 145, 2, 10),
(723, 145, 3, 10),
(724, 145, 4, 10),
(725, 145, 5, 10),
(726, 146, 1, 10),
(727, 146, 2, 10),
(728, 146, 3, 10),
(729, 146, 4, 10),
(730, 146, 5, 10),
(731, 147, 1, 10),
(732, 147, 2, 10),
(733, 147, 3, 10),
(734, 147, 4, 10),
(735, 147, 5, 10),
(736, 148, 1, 10),
(737, 148, 2, 10),
(738, 148, 3, 10),
(739, 148, 4, 10),
(740, 148, 5, 10),
(741, 149, 1, 10),
(742, 149, 2, 10),
(743, 149, 3, 10),
(744, 149, 4, 10),
(745, 149, 5, 10),
(746, 150, 1, 10),
(747, 150, 2, 10),
(748, 150, 3, 10),
(749, 150, 4, 10),
(750, 150, 5, 10),
(751, 151, 1, 10),
(752, 151, 2, 10),
(753, 151, 3, 10),
(754, 151, 4, 10),
(755, 151, 5, 10),
(756, 152, 1, 10),
(757, 152, 2, 10),
(758, 152, 3, 10),
(759, 152, 4, 10),
(760, 152, 5, 10),
(761, 153, 1, 10),
(762, 153, 2, 10),
(763, 153, 3, 10),
(764, 153, 4, 10),
(765, 153, 5, 10),
(766, 154, 1, 10),
(767, 154, 2, 10),
(768, 154, 3, 10),
(769, 154, 4, 10),
(770, 154, 5, 10),
(771, 155, 1, 10),
(772, 155, 2, 10),
(773, 155, 3, 10),
(774, 155, 4, 10),
(775, 155, 5, 10),
(776, 156, 1, 10),
(777, 156, 2, 10),
(778, 156, 3, 10),
(779, 156, 4, 10),
(780, 156, 5, 10),
(781, 157, 1, 10),
(782, 157, 2, 10),
(783, 157, 3, 10),
(784, 157, 4, 10),
(785, 157, 5, 10),
(786, 158, 1, 10),
(787, 158, 2, 10),
(788, 158, 3, 10),
(789, 158, 4, 10),
(790, 158, 5, 10),
(791, 159, 1, 10),
(792, 159, 2, 10),
(793, 159, 3, 10),
(794, 159, 4, 10),
(795, 159, 5, 10),
(796, 160, 1, 10),
(797, 160, 2, 10),
(798, 160, 3, 10),
(799, 160, 4, 10),
(800, 160, 5, 10),
(801, 161, 1, 10),
(802, 161, 2, 10),
(803, 161, 3, 10),
(804, 161, 4, 10),
(805, 161, 5, 10),
(806, 162, 1, 10),
(807, 162, 2, 10),
(808, 162, 3, 10),
(809, 162, 4, 10),
(810, 162, 5, 10),
(811, 163, 1, 10),
(812, 163, 2, 10),
(813, 163, 3, 10),
(814, 163, 4, 10),
(815, 163, 5, 10),
(816, 164, 1, 10),
(817, 164, 2, 10),
(818, 164, 3, 10),
(819, 164, 4, 10),
(820, 164, 5, 10),
(821, 165, 1, 10),
(822, 165, 2, 10),
(823, 165, 3, 10),
(824, 165, 4, 10),
(825, 165, 5, 10),
(826, 166, 1, 10),
(827, 166, 2, 10),
(828, 166, 3, 10),
(829, 166, 4, 10),
(830, 166, 5, 10),
(831, 167, 1, 10),
(832, 167, 2, 10),
(833, 167, 3, 10),
(834, 167, 4, 10),
(835, 167, 5, 10),
(836, 168, 1, 10),
(837, 168, 2, 10),
(838, 168, 3, 10),
(839, 168, 4, 10),
(840, 168, 5, 10),
(841, 169, 1, 10),
(842, 169, 2, 10),
(843, 169, 3, 10),
(844, 169, 4, 10),
(845, 169, 5, 10),
(846, 170, 1, 1),
(847, 170, 2, 1),
(848, 170, 3, 1),
(849, 170, 4, 1),
(850, 170, 5, 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `name` varchar(50) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `gender` int(11) DEFAULT NULL,
  `image` varchar(255) NOT NULL,
  `role_id` int(11) DEFAULT NULL,
  `address` varchar(100) NOT NULL,
  `status` enum('active','inactive','banned') NOT NULL DEFAULT 'active',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `email`, `name`, `phone`, `gender`, `image`, `role_id`, `address`, `status`, `created_at`, `updated_at`) VALUES
(1, 'admin12345', 'Admin12345', 'admin@gmail.com', 'Admin', '0908141453', 1, './src/main/java/config/image/roleImage/adminIcon.png', 1, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:48:58'),
(2, 'manager12345', 'Ma020', 'manager@gmail.com', 'Manager', '0908141452', 1, './src/main/java/config/image/roleImage/managerIcon.png', 2, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:49:03'),
(3, 'chinh12345', 'Chinh12345', 'chinh@gmail.com', 'Chinh', '0966782508', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:49:12'),
(4, 'cuong12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'cuong@gmail.com', 'Cuong', '0908141451', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(5, 'bao12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'bao@gmail.com', 'Bao', '0908141642', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(6, 'cat12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'cat@gmail.com', 'Cat', '0908141508', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(7, 'thanh12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'thanh@gmail.com', 'Thanh', '0908782456', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(8, 'danh12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'danh@gmail.com', 'Danh', '0908123856', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(9, 'thang12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'thang@gmail.com', 'Thang', '0963269711', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56'),
(10, 'trieu12345', '$2a$12$WXfAuG7UpCVbc3HdDx9q0e7IGZCLtgBRi09yhOcAzmGYTWwX6stqi', 'trieu@gmail.com', 'Trieu', '0913563532', 1, './src/main/java/config/image/roleImage/employeeIcon.png', 3, 'An Duong Vuong, Quan 5', 'active', '2025-11-16 06:47:56', '2025-11-16 06:47:56');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `user_permissions`
--

CREATE TABLE `user_permissions` (
  `id` int(11) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `permission_id` int(11) DEFAULT NULL,
  `status` enum('active','inactive') NOT NULL DEFAULT 'inactive'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `user_permissions`
--

INSERT INTO `user_permissions` (`id`, `user_id`, `permission_id`, `status`) VALUES
(1, 1, 1, 'active'),
(2, 1, 2, 'active'),
(3, 1, 3, 'active'),
(4, 1, 4, 'active'),
(5, 1, 5, 'active'),
(6, 1, 6, 'active'),
(7, 1, 7, 'active'),
(8, 2, 1, 'active'),
(9, 2, 2, 'active'),
(10, 2, 3, 'active'),
(11, 2, 4, 'active'),
(12, 2, 5, 'active'),
(13, 2, 6, 'inactive'),
(14, 2, 7, 'inactive'),
(15, 3, 1, 'active'),
(16, 3, 2, 'inactive'),
(17, 3, 3, 'active'),
(18, 3, 4, 'inactive'),
(19, 3, 5, 'active'),
(20, 3, 6, 'inactive'),
(21, 3, 7, 'inactive'),
(22, 4, 1, 'active'),
(23, 4, 2, 'inactive'),
(24, 4, 3, 'active'),
(25, 4, 4, 'inactive'),
(26, 4, 5, 'active'),
(27, 4, 6, 'inactive'),
(28, 4, 7, 'inactive'),
(29, 5, 1, 'active'),
(30, 5, 2, 'inactive'),
(31, 5, 3, 'active'),
(32, 5, 4, 'inactive'),
(33, 5, 5, 'active'),
(34, 5, 6, 'inactive'),
(35, 5, 7, 'inactive'),
(36, 6, 1, 'active'),
(37, 6, 2, 'inactive'),
(38, 6, 3, 'active'),
(39, 6, 4, 'inactive'),
(40, 6, 5, 'active'),
(41, 6, 6, 'inactive'),
(42, 6, 7, 'inactive'),
(43, 7, 1, 'active'),
(44, 7, 2, 'inactive'),
(45, 7, 3, 'active'),
(46, 7, 4, 'inactive'),
(47, 7, 5, 'active'),
(48, 7, 6, 'inactive'),
(49, 7, 7, 'inactive'),
(50, 8, 1, 'active'),
(51, 8, 2, 'inactive'),
(52, 8, 3, 'active'),
(53, 8, 4, 'inactive'),
(54, 8, 5, 'active'),
(55, 8, 6, 'inactive'),
(56, 8, 7, 'inactive'),
(57, 9, 1, 'active'),
(58, 9, 2, 'inactive'),
(59, 9, 3, 'inactive'),
(60, 9, 4, 'inactive'),
(61, 9, 5, 'active'),
(62, 9, 6, 'inactive'),
(63, 9, 7, 'inactive'),
(64, 10, 1, 'active'),
(65, 10, 2, 'inactive'),
(66, 10, 3, 'active'),
(67, 10, 4, 'inactive'),
(68, 10, 5, 'active'),
(69, 10, 6, 'inactive'),
(70, 10, 7, 'inactive');

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `discounts`
--
ALTER TABLE `discounts`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `discount_items`
--
ALTER TABLE `discount_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `discount_id` (`discount_id`),
  ADD KEY `category_id` (`category_id`);

--
-- Chỉ mục cho bảng `imports`
--
ALTER TABLE `imports`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Chỉ mục cho bảng `import_items`
--
ALTER TABLE `import_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `import_id` (`import_id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `size_id` (`size_id`);

--
-- Chỉ mục cho bảng `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`),
  ADD KEY `customer_id` (`customer_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Chỉ mục cho bảng `order_items`
--
ALTER TABLE `order_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `order_id` (`order_id`),
  ADD KEY `size_id` (`size_id`),
  ADD KEY `product_id` (`product_id`);

--
-- Chỉ mục cho bảng `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`id`),
  ADD KEY `order_id` (`order_id`),
  ADD KEY `method_id` (`method_id`);

--
-- Chỉ mục cho bảng `payment_methods`
--
ALTER TABLE `payment_methods`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `permissions`
--
ALTER TABLE `permissions`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `points`
--
ALTER TABLE `points`
  ADD PRIMARY KEY (`id`),
  ADD KEY `customer_id` (`customer_id`);

--
-- Chỉ mục cho bảng `point_transactions`
--
ALTER TABLE `point_transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `customer_id` (`customer_id`);

--
-- Chỉ mục cho bảng `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD KEY `category_id` (`category_id`);

--
-- Chỉ mục cho bảng `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `role_id` (`role_id`),
  ADD KEY `permission_id` (`permission_id`);

--
-- Chỉ mục cho bảng `sizes`
--
ALTER TABLE `sizes`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `size_items`
--
ALTER TABLE `size_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `product_id` (`product_id`),
  ADD KEY `size_id` (`size_id`);

--
-- Chỉ mục cho bảng `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD KEY `role_id` (`role_id`);

--
-- Chỉ mục cho bảng `user_permissions`
--
ALTER TABLE `user_permissions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT cho bảng `customers`
--
ALTER TABLE `customers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `discounts`
--
ALTER TABLE `discounts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `discount_items`
--
ALTER TABLE `discount_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `imports`
--
ALTER TABLE `imports`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `import_items`
--
ALTER TABLE `import_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=176;

--
-- AUTO_INCREMENT cho bảng `orders`
--
ALTER TABLE `orders`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `order_items`
--
ALTER TABLE `order_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `payments`
--
ALTER TABLE `payments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `payment_methods`
--
ALTER TABLE `payment_methods`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT cho bảng `permissions`
--
ALTER TABLE `permissions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT cho bảng `points`
--
ALTER TABLE `points`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `point_transactions`
--
ALTER TABLE `point_transactions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `products`
--
ALTER TABLE `products`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=171;

--
-- AUTO_INCREMENT cho bảng `roles`
--
ALTER TABLE `roles`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT cho bảng `role_permissions`
--
ALTER TABLE `role_permissions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT cho bảng `sizes`
--
ALTER TABLE `sizes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT cho bảng `size_items`
--
ALTER TABLE `size_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=851;

--
-- AUTO_INCREMENT cho bảng `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `user_permissions`
--
ALTER TABLE `user_permissions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=71;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `discount_items`
--
ALTER TABLE `discount_items`
  ADD CONSTRAINT `discount_items_ibfk_1` FOREIGN KEY (`discount_id`) REFERENCES `discounts` (`id`),
  ADD CONSTRAINT `discount_items_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`);

--
-- Các ràng buộc cho bảng `imports`
--
ALTER TABLE `imports`
  ADD CONSTRAINT `imports_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Các ràng buộc cho bảng `import_items`
--
ALTER TABLE `import_items`
  ADD CONSTRAINT `import_items_ibfk_1` FOREIGN KEY (`import_id`) REFERENCES `imports` (`id`),
  ADD CONSTRAINT `import_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  ADD CONSTRAINT `import_items_ibfk_3` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`);

--
-- Các ràng buộc cho bảng `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  ADD CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Các ràng buộc cho bảng `order_items`
--
ALTER TABLE `order_items`
  ADD CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`),
  ADD CONSTRAINT `order_items_ibfk_3` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`);

--
-- Các ràng buộc cho bảng `payments`
--
ALTER TABLE `payments`
  ADD CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `payments_ibfk_2` FOREIGN KEY (`method_id`) REFERENCES `payment_methods` (`id`);

--
-- Các ràng buộc cho bảng `points`
--
ALTER TABLE `points`
  ADD CONSTRAINT `points_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`);

--
-- Các ràng buộc cho bảng `point_transactions`
--
ALTER TABLE `point_transactions`
  ADD CONSTRAINT `point_transactions_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`);

--
-- Các ràng buộc cho bảng `products`
--
ALTER TABLE `products`
  ADD CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`);

--
-- Các ràng buộc cho bảng `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD CONSTRAINT `role_permissions_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  ADD CONSTRAINT `role_permissions_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`);

--
-- Các ràng buộc cho bảng `size_items`
--
ALTER TABLE `size_items`
  ADD CONSTRAINT `size_items_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  ADD CONSTRAINT `size_items_ibfk_2` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`);

--
-- Các ràng buộc cho bảng `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`);

--
-- Các ràng buộc cho bảng `user_permissions`
--
ALTER TABLE `user_permissions`
  ADD CONSTRAINT `user_permissions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
