package com.oms.mobile.domain.model;

/**
 * Order: Sipariş domain modeli.
 * Sisteme kayıtlı bir siparişin tüm detaylarını (müşteri, ürün, fiyat, tarih vb.) barındırır.
 */
public class Order {
    private final int id;          // Siparişin benzersiz ID'si
    private final int customerId;  // Müşteri ID'si
    private final int productId;   // Ürün ID'si
    private final double price;    // Sipariş tarihindeki birim fiyat
    private final String date;     // Sipariş tarihi
    private final String note;     // Siparişe dair özel notlar
    private final Customer customer; // İlişkili müşteri nesnesi (detaylı)
    private final Product product;   // İlişkili ürün nesnesi (detaylı)

    public Order(int id, int customerId, int productId, double price, String date, String note,
                 Customer customer, Product product) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.price = price;
        this.date = date;
        this.note = note;
        this.customer = customer;
        this.product = product;
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getProductId() {
        return productId;
    }

    public double getPrice() {
        return price;
    }

    public String getDate() {
        return date;
    }

    public String getNote() {
        return note;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Product getProduct() {
        return product;
    }
}
