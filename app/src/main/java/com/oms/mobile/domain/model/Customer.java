package com.oms.mobile.domain.model;

/**
 * Customer: Müşteri domain modeli.
 * Uygulama içerisinde müşteri verilerinin temsil edildiği temel sınıftır.
 */
public class Customer {
    private final int id;          // Müşterinin sistemdeki benzersiz kimliği
    private final String name;     // Müşterinin adı veya ticari ünvanı
    private final String mail;     // İletişim e-posta adresi
    private final String phone;    // İletişim telefon numarası
    private final String address;  // Teslimat veya fatura adresi
    private final CustomerType type; // Müşteri tipi (Bireysel/Kurumsal)

    public Customer(int id, String name, String mail, String phone, String address, CustomerType type) {
        this.id = id;
        this.name = name;
        this.mail = mail;
        this.phone = phone;
        this.address = address;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMail() {
        return mail;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public CustomerType getType() {
        return type;
    }
}
