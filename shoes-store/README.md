# Shoes Store – Phần mềm quản lý cửa hàng giày (v2.0)

Ứng dụng desktop Java Swing quản lý bán hàng cho cửa hàng giày: bán hàng tại quầy (POS), hóa đơn,
khách hàng tích điểm, khuyến mãi theo thương hiệu, sản phẩm – size – tồn kho, nhập hàng từ nhà cung cấp,
nhân viên và phân quyền, thống kê doanh thu.

## Công nghệ

- Java 17+, Maven
- Swing + FlatLaf (giao diện), JCalendar (chọn ngày)
- Microsoft SQL Server 2016 trở lên (đã thử với SQL Server 2022 Express) qua Microsoft JDBC Driver 12.8
- jBCrypt (mã hóa mật khẩu), iText 5 (in hóa đơn PDF), Apache POI (xuất Excel)
- JUnit 5 (kiểm thử tích hợp)

## Cài đặt và chạy

1. **Cài SQL Server** (Express là đủ) và SQL Server Management Studio (SSMS).
2. **Tạo CSDL**: mở `database/shoesstore_sqlserver.sql` trong SSMS rồi bấm **Execute (F5)**,
   hoặc dùng lệnh: `sqlcmd -S localhost\SQLEXPRESS -E -i database\shoesstore_sqlserver.sql`
   - Script tạo CSDL `ShoesStore` (nếu chưa có) rồi **xóa và tạo lại** toàn bộ bảng với dữ liệu mẫu.
   - Ngày của hóa đơn, phiếu nhập, khuyến mãi mẫu được tính lùi từ ngày chạy script, nên trang Tổng quan
     và Thống kê luôn có số liệu.
3. **Cấu hình kết nối** trong `src/main/java/config/database.properties`, hoặc tạo file `database.properties`
   cùng nội dung đặt cạnh nơi chạy chương trình (file bên ngoài được ưu tiên):
   ```properties
   server=localhost
   instance=SQLEXPRESS
   port=
   database=ShoesStore
   user=
   password=
   ```
   - `user` để trống: đăng nhập bằng tài khoản Windows (giống *Windows Authentication* trong SSMS).
   - Dùng tài khoản SQL Server: điền `user=sa` và `password=...` (cần bật *SQL Server and Windows Authentication mode*).
   - `port` để trống: chương trình tự dò cổng TCP của instance trên máy (SQL Express mặc định dùng cổng động).
     Nếu đã đặt cổng cố định trong *SQL Server Configuration Manager* thì ghi số cổng, ví dụ `1433`.
     SQL Server cài bản Developer/Standard mặc định: để trống `instance` và ghi `port=1433`.
   - Cần bật giao thức **TCP/IP** của instance (SQL Server Configuration Manager → SQL Server Network
     Configuration → Protocols for SQLEXPRESS → TCP/IP → Enabled, rồi khởi động lại dịch vụ SQL Server).
4. **Chạy chương trình**
   - Từ IDE: chạy `com.shoesstore.Application` (thư mục làm việc là thư mục dự án).
   - Bằng Maven: `mvn compile exec:java`
   - Đóng gói: `mvn package -DskipTests` → chạy `java -jar target/shoes-store.jar`

Khi đăng nhập bằng tài khoản Windows, chương trình tự chép file `mssql-jdbc_auth-12.8.1.x64.dll` (thư viện
xác thực của Microsoft, đi kèm trong chương trình) ra thư mục đang chạy.

## Tài khoản mẫu

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin12345` | `Admin12345` |
| Quản lý | `manager12345` | `Manager12345` |
| Nhân viên | `chinh12345` | `Chinh12345` |

Các nhân viên khác: `cuong12345`, `bao12345`, `cat12345`, `thanh12345`, `danh12345`, `thang12345`,
`trieu12345` – mật khẩu là tên đăng nhập viết hoa chữ cái đầu (ví dụ `Cuong12345`).

## Dữ liệu mẫu

- 8 thương hiệu: Nike, Adidas, Converse, Vans, Puma, New Balance, ASICS, Onitsuka Tiger.
- 31 mẫu giày có ảnh thật (nguồn và giấy phép ảnh: `IMAGE_CREDITS.md`), size 36–44 tùy giày nam/nữ/unisex.
- 4 nhà cung cấp, 5 phiếu nhập, khoảng 160 hóa đơn trong 3 tháng gần nhất, 15 khách hàng thân thiết có điểm tích lũy,
  1 chương trình khuyến mãi đã kết thúc và 1 chương trình đang chạy (Nike & Adidas giảm 10%).
- Tồn kho khớp đúng bằng tổng nhập trừ tổng bán.

## Chức năng

| Màn hình | Nội dung |
|---|---|
| Tổng quan | Doanh thu hôm nay/tháng, biểu đồ 14 ngày, hóa đơn gần đây, hàng sắp hết |
| Bán hàng | Lưới sản phẩm có ảnh, lọc theo thương hiệu, chọn size theo tồn kho, giỏ hàng, tìm/thêm khách theo SĐT, dùng điểm, tiền mặt/chuyển khoản, tính tiền thối, in hóa đơn PDF |
| Hóa đơn | Lọc theo thời gian/từ khóa, xem chi tiết, in lại PDF, **hủy hóa đơn** (hoàn kho, hoàn điểm), xuất Excel |
| Khách hàng | Thêm/sửa/xóa, điểm tích lũy, lịch sử mua hàng |
| Khuyến mãi | Chương trình giảm % theo thương hiệu, có thời hạn; tự áp dụng khi bán |
| Sản phẩm | Thêm/sửa (ảnh, giá, thương hiệu, giới tính), ngừng/mở bán, xóa (tự chuyển sang ngừng bán nếu đã có giao dịch) |
| Thương hiệu & Size | Quản lý danh mục thương hiệu và size giày |
| Tồn kho | Tồn theo từng size, lọc hàng sắp hết, xuất Excel |
| Nhập hàng | Tạo phiếu nhập (nhiều sản phẩm/size), chọn nhà cung cấp, tự cộng tồn kho, in PDF |
| Nhà cung cấp | Thêm/sửa/xóa nhà cung cấp |
| Nhân viên | Thêm/sửa, khóa/mở khóa, đặt lại mật khẩu |
| Thống kê | Doanh thu theo ngày/tháng, sản phẩm bán chạy, theo thương hiệu, theo nhân viên, khách mua nhiều; xuất Excel |
| Phân quyền | Quyền mặc định theo vai trò và quyền riêng từng nhân viên |
| Tài khoản của tôi | Xem thông tin, đổi mật khẩu |

**Quy tắc nghiệp vụ**

- Thanh toán chạy trong một transaction: kiểm tra và trừ tồn kho, lưu hóa đơn, chi tiết, thanh toán, điểm.
  Nếu một bước lỗi (ví dụ thiếu hàng) thì không có gì được ghi.
- Tích điểm: mỗi 10.000 đ thanh toán được 1 điểm; 1 điểm dùng thay 100 đ.
- Giá trong chi tiết hóa đơn là giá **sau khuyến mãi** tại thời điểm bán, nên in lại hóa đơn cũ vẫn đúng.
- Mật khẩu lưu bằng BCrypt. Tài khoản cũ có mật khẩu dạng thô vẫn đăng nhập được và được tự chuyển sang BCrypt.
- Quản trị viên luôn có đủ quyền. Sửa sản phẩm/danh mục và hủy hóa đơn cần vai trò Quản lý trở lên.

## Ghi chú về CSDL

Khi khởi động, `SchemaUpdater` kiểm tra CSDL đã được tạo và tự bổ sung dữ liệu danh mục bắt buộc nếu thiếu
(quyền, phương thức thanh toán, khách vãng lai). Bản cũ của đồ án dùng MySQL; script MySQL gốc vẫn giữ ở
`database/legacy-mysql/shoestore_v1_mysql.sql` để tham khảo, nhưng chương trình hiện chỉ kết nối SQL Server.

## Kiểm thử

Các test tích hợp (`src/test/java`) chạy trên một CSDL **thử nghiệm riêng** `ShoesStore_Test` và chỉ chạy khi
tên CSDL có chữ `test`, để không bao giờ ghi vào dữ liệu thật:

```powershell
# tạo CSDL thử nghiệm từ script (đổi tên ShoesStore -> ShoesStore_Test)
(Get-Content database\shoesstore_sqlserver.sql -Encoding UTF8) -replace 'ShoesStore','ShoesStore_Test' |
  Set-Content test.sql -Encoding UTF8
sqlcmd -S localhost\SQLEXPRESS -E -f 65001 -i test.sql
mvn test
```

Nếu không kết nối được CSDL thử nghiệm, các test tự bỏ qua.

## Cấu trúc mã nguồn

```
src/main/java/
  com/shoesstore/
    Application.java   điểm khởi động
    models/            đối tượng dữ liệu
    dao/               truy cập CSDL (DatabaseConnection có transaction)
    bus/               kiểm tra dữ liệu cơ bản
    service/           nghiệp vụ: bán hàng, nhập hàng, khuyến mãi, báo cáo, nhân viên, nâng cấp CSDL
    ui/                giao diện mới (MainFrame, LoginFrame, các trang trong ui/pages)
  services/            đăng nhập/phân quyền, mã hóa mật khẩu, PDF, Excel, định dạng, kiểm tra dữ liệu
  config/              database.properties, ảnh đại diện nhân viên
  resources/           icon, font, ảnh sản phẩm (resources/products)
  native/              DLL xác thực Windows của Microsoft JDBC Driver
database/
  shoesstore_sqlserver.sql  CSDL SQL Server kèm dữ liệu mẫu
  legacy-mysql/             CSDL MySQL của phiên bản 1 (chỉ để tham khảo)
```
