# Mộc Leather – Website bán đồ da trực tuyến

Đồ án môn Công nghệ Web: lập trình **JSP - Servlet theo mô hình MVC**, cơ sở dữ liệu **MySQL**, có phân quyền **Guest / User / Admin**.

## Công nghệ

- Java 17+, Jakarta Servlet 6, JSP + JSTL 3
- Apache Tomcat 10.1
- MySQL 8+ (JDBC `mysql-connector-j`)
- Maven (đóng gói WAR)

## Cấu trúc MVC

```
src/main/java/com/leather/
├── model/        Model: User, Category, Product, Order, OrderItem, CartItem
├── dao/          Truy cập CSDL: UserDAO, CategoryDAO, ProductDAO, OrderDAO
├── controller/   Controller: các Servlet
├── filter/       AuthFilter (phân quyền), EncodingFilter (UTF-8)
└── util/         DBContext (kết nối), PasswordUtil (SHA-256)
src/main/webapp/
├── WEB-INF/views/   View: JSP (common, public, user, admin)
└── assets/css/      Giao diện
database/            schema.sql, seed.sql, create_user.sql
```

## Phân quyền

| Chức năng | Guest | User | Admin |
|---|:-:|:-:|:-:|
| Xem trang chủ, danh sách, chi tiết sản phẩm | ✔ | ✔ | ✔ |
| Tìm kiếm sản phẩm (tên, danh mục, khoảng giá, sắp xếp) | ✔ | ✔ | ✔ |
| Đăng ký, đăng nhập | ✔ | | |
| Giỏ hàng: thêm / cập nhật / xóa | | ✔ | ✔ |
| Đặt hàng, xem đơn, hủy đơn chờ xác nhận | | ✔ | ✔ |
| Cập nhật thông tin cá nhân, đổi mật khẩu | | ✔ | ✔ |
| Quản lý sản phẩm (xem, thêm, sửa, xóa, tìm kiếm) | | | ✔ |
| Quản lý danh mục (xem, thêm, sửa, xóa) | | | ✔ |
| Quản lý đơn hàng (xem, tìm kiếm, cập nhật trạng thái, xóa) | | | ✔ |
| Quản lý người dùng (xem, tìm kiếm, đổi quyền, xóa) | | | ✔ |
| Đánh giá sản phẩm đã mua, danh sách yêu thích, mã giảm giá | | ✔ | ✔ |
| Quản lý mã giảm giá, kiểm duyệt đánh giá, thống kê, xuất CSV | | | ✔ |

## Tính năng kỹ thuật nổi bật

- **AJAX (Fetch API + JSON)**: thêm vào giỏ hàng và thả tim yêu thích không tải lại trang, có thông báo toast; gợi ý tìm kiếm trực tiếp (`/api/suggest`, debounce, điều hướng bằng bàn phím).
- **Phân trang phía server** bằng `LIMIT/OFFSET`, giữ nguyên bộ lọc và sắp xếp.
- **Đánh giá sản phẩm**: chấm 1–5 sao, chỉ khách đã nhận hàng mới được đánh giá, biểu đồ phân bố sao, admin kiểm duyệt.
- **Danh sách yêu thích** theo từng tài khoản.
- **Mã giảm giá**: admin CRUD, kiểm tra hạn dùng / đơn tối thiểu / số lượt, áp dụng ở giỏ hàng; trừ tồn kho và lượt dùng mã trong cùng một **transaction**.
- **Thanh toán chuyển khoản** hiển thị mã VietQR (tài khoản demo).
- **Dashboard thống kê** với Chart.js: doanh thu 6 tháng, trạng thái đơn, top sản phẩm bán chạy, doanh thu theo danh mục.
- **Upload ảnh sản phẩm** (multipart, kiểm tra định dạng và dung lượng, chống path traversal khi phục vụ ảnh).
- **Xuất đơn hàng ra CSV** (UTF-8 BOM, mở được bằng Excel).
- **Ghi nhớ đăng nhập** bằng token ngẫu nhiên lưu CSDL + cookie HttpOnly; quay lại trang đang xem sau khi đăng nhập.
- **Bảo mật**: mật khẩu băm SHA-256, PreparedStatement chống SQL injection, escape dữ liệu đầu ra chống XSS, filter phân quyền, session chỉ dùng cookie.

## Cài đặt và chạy

1. Tạo CSDL (nhập mật khẩu root MySQL khi được hỏi):

   ```bash
   cat database/schema.sql database/seed.sql database/create_user.sql | mysql -u root -p
   ```

   Ứng dụng kết nối bằng tài khoản MySQL `leather` / `leather123` (sửa trong `src/main/resources/db.properties` nếu muốn dùng tài khoản khác).

2. Đóng gói:

   ```bash
   mvn clean package
   ```

3. Chép `target/leather-shop.war` vào thư mục `webapps` của Tomcat 10.1 rồi khởi động Tomcat, mở <http://localhost:8080/leather-shop/>.

   Hoặc mở project bằng NetBeans / IntelliJ IDEA và chạy trên Tomcat 10.1.

## Tài khoản mẫu

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Admin | admin | admin123 |
| User | user | user123 |
| User | lananh | 123456 |

Ảnh upload được lưu tại thư mục `~/leather-shop-uploads`.

Mã giảm giá mẫu: `CHAOBAN10`, `MOCLEATHER20`, `GIAM5`.

Ảnh sản phẩm lấy từ Unsplash, chỉ dùng cho mục đích học tập.
