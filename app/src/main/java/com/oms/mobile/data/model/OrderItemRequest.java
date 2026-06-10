package com.oms.mobile.data.model;

/**
 * OrderItemRequest: Sipariş oluştururken her bir kalem (ürün ve fiyat) için 
 * kullanılan veri transfer nesnesidir.
 */
public class OrderItemRequest {
    private final int productId; // Sipariş edilecek ürünün ID'si
    private final double price;  // Ürünün sipariş anındaki fiyatı

    public OrderItemRequest(int productId, double price) {
        this.productId = productId;
        this.price = price;
    }

    public int getProductId() {
        return productId;
    }

    public double getPrice() {
        return price;
    }
}
