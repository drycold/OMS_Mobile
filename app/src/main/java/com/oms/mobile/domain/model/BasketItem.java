package com.oms.mobile.domain.model;

/**
 * BasketItem: Kullanıcının sepetindeki bir satırı temsil eden domain modelidir.
 * Ürün bilgisini ve veritabanı ID'sini bir arada tutar.
 */
public class BasketItem {

    private final int id;          // Sepet satırının ID'si
    private final int productId;   // Sepetteki ürünün ID'si
    private final Product product; // Ürünün tüm detaylarını içeren nesne

    public BasketItem(int id, int productId, Product product) {
        this.id = id;
        this.productId = productId;
        this.product = product;
    }

    public int getId() {
        return id;
    }

    public int getProductId() {
        return productId;
    }

    public Product getProduct() {
        return product;
    }
}
