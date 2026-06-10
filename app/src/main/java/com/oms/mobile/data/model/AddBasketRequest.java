package com.oms.mobile.data.model;

/**
 * AddBasketRequest: Sepete ürün eklemek için kullanılan istek gövdesi.
 * API'ye gönderilen verinin yapısını belirler.
 */
public class AddBasketRequest {
    // Sepete eklenecek ürünün benzersiz kimliği
    private final int productId;

    public AddBasketRequest(int productId) {
        this.productId = productId;
    }

    public int getProductId() {
        return productId;
    }
}
