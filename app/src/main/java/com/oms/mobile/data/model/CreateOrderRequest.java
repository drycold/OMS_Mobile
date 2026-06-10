package com.oms.mobile.data.model;

import java.util.List;

/**
 * CreateOrderRequest: Yeni bir sipariş oluşturmak için sunucuya gönderilen veri paketidir.
 * Seçilen müşteri, sepetteki ürünler ve ek bilgileri içerir.
 */
public class CreateOrderRequest {
    private int customerId;               // Siparişi veren müşterinin sistemdeki numarası
    private List<OrderItemRequest> items; // Sipariş edilen ürünlerin listesi (ID ve Fiyat)
    private String date;                  // Siparişin oluşturulma tarihi
    private String note;                  // Siparişe eklenen opsiyonel açıklama

    public CreateOrderRequest(int customerId, List<OrderItemRequest> items, String date, String note) {
        this.customerId = customerId;
        this.items = items;
        this.date = date;
        this.note = note;
    }

    public int getCustomerId() {
        return customerId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public String getDate() {
        return date;
    }

    public String getNote() {
        return note;
    }
}
