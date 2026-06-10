package com.oms.mobile.data.model;

/**
 * BasketDto: API'den gelen ham sepet öğesi verilerini temsil eder.
 * Sepetteki her bir satırı (ürün ve ID) tutar.
 */
public class BasketDto {
    private int id;             // Sepet öğesinin benzersiz kimliği
    private int productId;      // Sepetteki ürünün ID'si
    private ProductDto product; // Ürünün detaylı bilgileri (DTO olarak)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public ProductDto getProduct() {
        return product;
    }

    public void setProduct(ProductDto product) {
        this.product = product;
    }
}
