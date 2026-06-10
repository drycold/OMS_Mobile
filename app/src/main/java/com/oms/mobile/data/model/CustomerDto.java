package com.oms.mobile.data.model;

/**
 * CustomerDto: API'den gelen ham müşteri verilerini temsil eder.
 * Müşteri bilgilerinin sunucu ile alışverişinde kullanılır.
 */
public class CustomerDto {
    private int id;         // Müşteri ID
    private String name;    // Müşteri adı/ünvanı
    private String mail;    // E-posta adresi
    private String phone;   // Telefon numarası
    private String address; // Açık adres
    private String type;    // Müşteri tipi (PERSON veya COMPANY)

    public CustomerDto() {
    }

    public CustomerDto(int id, String name, String mail, String phone, String address, String type) {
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

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
