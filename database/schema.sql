DROP DATABASE IF EXISTS leather_shop;
CREATE DATABASE leather_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE leather_shop;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    address VARCHAR(255),
    role VARCHAR(10) NOT NULL DEFAULT 'user',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category_id INT NOT NULL,
    price DOUBLE NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    material VARCHAR(100),
    color VARCHAR(50),
    description TEXT,
    image VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    note VARCHAR(255),
    total DOUBLE NOT NULL,
    discount DOUBLE NOT NULL DEFAULT 0,
    coupon_code VARCHAR(30),
    status VARCHAR(30) NOT NULL DEFAULT 'Chờ xác nhận',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT,
    product_name VARCHAR(150) NOT NULL,
    image VARCHAR(500),
    price DOUBLE NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
);

CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (product_id, user_id),
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE wishlist (
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE coupons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    discount_percent INT NOT NULL,
    max_discount DOUBLE NOT NULL DEFAULT 0,
    min_order DOUBLE NOT NULL DEFAULT 0,
    quantity INT NOT NULL DEFAULT 0,
    expired_at DATE NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE remember_tokens (
    token VARCHAR(64) PRIMARY KEY,
    user_id INT NOT NULL,
    expired_at DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (username, password, full_name, email, phone, address, role) VALUES
('admin', SHA2('admin123', 256), 'Quản Trị Viên', 'admin@mocleather.vn', '0901234567', '12 Lê Lợi, Quận 1, TP.HCM', 'admin'),
('user', SHA2('user123', 256), 'Nguyễn Văn An', 'an.nguyen@gmail.com', '0912345678', '45 Trần Phú, Hà Đông, Hà Nội', 'user'),
('lananh', SHA2('123456', 256), 'Trần Lan Anh', 'lananh@gmail.com', '0987654321', '88 Nguyễn Huệ, Huế', 'user');

INSERT INTO categories (name, description) VALUES
('Giày da nam', 'Giày tây, giày lười, boot da bò thật cho nam'),
('Giày da nữ', 'Giày cao gót, giày bệt, boot cổ ngắn da thật cho nữ'),
('Dép & Sandal', 'Dép da, sandal da thủ công thoáng mát'),
('Túi xách', 'Túi tote, túi đeo chéo, balo da'),
('Ví da', 'Ví nam, ví nữ, ví đựng thẻ'),
('Thắt lưng', 'Thắt lưng da bò khóa kim, khóa tự động');
