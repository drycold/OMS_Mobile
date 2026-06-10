package com.oms.mobile.domain.model;

/**
 * Product: Uygulama içinde kullanılan ana Ürün modelidir.
 * Domain katmanında yer alır ve iş mantığı kurallarının merkezindedir.
 */
public class Product {
    private final int id;      // Ürünün benzersiz ID'si
    private final String name; // Ürün adı
    private final String code; // Stok takip kodu (SKU)
    private final double price;// Ürün birim fiyatı
    private final int stock;   // Mevcut stok adedi

    public Product(int id, String name, String code, double price, int stock) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.price = price;
        this.stock = stock;
    }

    // Veri güvenliği için alanlar 'final' tanımlanmıştır ve sadece Getter metodları sunulur.

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
