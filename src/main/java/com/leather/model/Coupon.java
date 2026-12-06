package com.leather.model;

import java.sql.Date;
import java.text.DecimalFormat;

public class Coupon {
    private int id;
    private String code;
    private int discountPercent;
    private double maxDiscount;
    private double minOrder;
    private int quantity;
    private Date expiredAt;
    private boolean active;

    public Coupon() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public int getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }
    public double getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(double maxDiscount) { this.maxDiscount = maxDiscount; }
    public double getMinOrder() { return minOrder; }
    public void setMinOrder(double minOrder) { this.minOrder = minOrder; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Date getExpiredAt() { return expiredAt; }
    public void setExpiredAt(Date expiredAt) { this.expiredAt = expiredAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isExpired() {
        if (expiredAt == null) {
            return true;
        }
        return expiredAt.toLocalDate().isBefore(java.time.LocalDate.now());
    }

    public static String formatMoney(double value) {
        return new DecimalFormat("#,###").format(value).replace(',', '.') + "₫";
    }

    public String validate(double subtotal) {
        if (!active) {
            return "Mã giảm giá hiện không được áp dụng";
        }
        if (isExpired()) {
            return "Mã giảm giá đã hết hạn";
        }
        if (quantity <= 0) {
            return "Mã giảm giá đã hết lượt sử dụng";
        }
        if (subtotal < minOrder) {
            return "Đơn hàng tối thiểu " + formatMoney(minOrder) + " để dùng mã này";
        }
        return null;
    }

    public double calcDiscount(double subtotal) {
        double discount = Math.round(subtotal * discountPercent / 100.0);
        if (maxDiscount > 0 && discount > maxDiscount) {
            discount = maxDiscount;
        }
        if (discount > subtotal) {
            discount = subtotal;
        }
        return discount;
    }
}
