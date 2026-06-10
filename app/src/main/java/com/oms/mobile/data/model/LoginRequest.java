package com.oms.mobile.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * Giriş isteği için veri transfer nesnesi.
 */
public class LoginRequest {

    @SerializedName("mail")
    private String mail;

    @SerializedName("password")
    private String password;

    public LoginRequest(String mail, String password) {
        this.mail = mail;
        this.password = password;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
