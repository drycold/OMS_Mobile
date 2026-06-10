package com.oms.mobile.data.model;

/**
 * Giriş yanıtı için kullanılan veri transfer nesnesi.
 */
public class LoginResponse {
    private String token;
    private UserDto user;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
        this.user = user;
    }
}
