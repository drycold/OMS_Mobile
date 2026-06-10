package com.oms.mobile.data.model;

/**
 * ProductDto: API'den gelen ham ürün verilerini temsil eden veri transfer nesnesidir.
 * Java Bean standartlarına uygun olarak getter ve setter metodları içerir.
 */
public class ProductDto {
    private int id;         // Ürünün benzersiz numarası
    private String name;    // Ürün adı
    private String code;    // Ürün barkod veya stok kodu
    private double price;   // Ürün birim fiyatı
    private int stock;      // Depodaki stok miktarı

    public ProductDto() {
    }

    public ProductDto(int id, String name, String code, double price, int stock) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.price = price;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
