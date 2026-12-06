CREATE USER IF NOT EXISTS 'leather'@'localhost' IDENTIFIED BY 'leather123';
GRANT ALL PRIVILEGES ON leather_shop.* TO 'leather'@'localhost';
FLUSH PRIVILEGES;
