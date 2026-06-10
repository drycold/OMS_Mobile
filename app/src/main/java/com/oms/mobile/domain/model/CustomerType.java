package com.oms.mobile.domain.model;

/**
 * CustomerType: Müşteri tiplerini (Bireysel veya Kurumsal) temsil eden enum.
 */
public enum CustomerType {
    PERSON,  // Bireysel müşteri
    COMPANY; // Kurumsal (Şirket) müşteri

    /**
     * String değerden CustomerType enum sabitine güvenli dönüşüm yapar.
     * @param value Dönüştürülecek metin (örneğin API'den gelen değer).
     * @return CustomerType sabiti, hata durumunda varsayılan olarak PERSON döner.
     */
    public static CustomerType fromString(String value) {
        if (value == null || value.isEmpty()) {
            return PERSON;
        }
        try {
            return CustomerType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            // Eğer bilinmeyen bir değer gelirse varsayılan olarak PERSON kabul edilir.
            return PERSON;
        }
    }
}
