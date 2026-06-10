package com.oms.mobile.data.model;

/**
 * OrderDto: Sunucu (Backend) ile yapılan veri alışverişinde sipariş bilgilerini taşımak için kullanılır.
 * API'den gelen JSON yanıtının Java nesnesine dönüştürülmüş halidir.
 */
public class OrderDto {
    private int id;                 // Siparişin sistemdeki benzersiz kimliği
    private int customerId;         // Siparişi veren müşterinin ID'si
    private int productId;          // Sipariş edilen ürünün ID'si
    private double price;           // Ürünün sipariş anındaki fiyatı
    private String date;            // Siparişin oluşturulma tarihi
    private String note;            // Siparişe eklenen özel açıklama veya not
    private CustomerDto customer;   // Siparişi veren müşterinin tüm detaylı bilgileri
    private ProductDto product;     // Sipariş edilen ürünün tüm detaylı bilgileri

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public CustomerDto getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDto customer) {
        this.customer = customer;
    }

    public ProductDto getProduct() {
        return product;
    }

    public void setProduct(ProductDto product) {
        this.product = product;
    }
}
