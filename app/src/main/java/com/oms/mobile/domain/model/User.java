package com.oms.mobile.domain.model;

/**
 * User: Uygulama içindeki kullanıcı profilini temsil eden domain modelidir.
 * Genellikle giriş yapan personelin bilgilerini tutar.
 */
public class User {
    private final int id;      // Kullanıcının sistemdeki benzersiz numarası
    private final String name; // Kullanıcının tam adı
    private final String mail; // Kullanıcının e-posta adresi

    public User(int id, String name, String mail) {
        this.id = id;
        this.name = name;
        this.mail = mail;
    }

    // Getter metodları: Verilerin sadece okunabilir olmasını sağlayarak tutarlılığı koruruz.

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMail() {
        return mail;
    }
}
