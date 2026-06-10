package com.oms.mobile.data.repository;

import com.oms.mobile.data.local.SessionManager;
import com.oms.mobile.data.mapper.ModelMapper;
import com.oms.mobile.data.model.LoginRequest;
import com.oms.mobile.data.model.LoginResponse;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.domain.model.User;
import com.oms.mobile.util.ApiErrorParser;
import com.oms.mobile.util.Resource;

import retrofit2.Response;

/**
 * AuthRepository: Kimlik doğrulama (Login/Logout) süreçlerini yöneten sınıftır.
 * API çağrılarını yapar ve sonuçları (başarı/hata) Resource formatında döndürür.
 */
public class AuthRepository {

    private final ApiService apiService;
    private final SessionManager sessionManager;

    public AuthRepository(ApiService apiService, SessionManager sessionManager) {
        this.apiService = apiService;
        this.sessionManager = sessionManager;
    }

    /**
     * Kullanıcı girişi işlemini gerçekleştirir.
     * Başarılı olursa dönen JWT token ve kullanıcı verilerini SessionManager'a kaydeder.
     */
    public Resource<User> login(String mail, String password) {
        try {
            // Senkron API çağrısı (ViewModel bunu arka plan thread'inde çalıştırır)
            Response<LoginResponse> response = apiService
                    .login(new LoginRequest(mail, password))
                    .execute();

            if (response.isSuccessful() && response.body() != null) {
                LoginResponse body = response.body();
                User user = ModelMapper.toUser(body.getUser());
                
                if (user == null || body.getToken() == null) {
                    return Resource.error("Geçersiz sunucu yanıtı");
                }
                
                // Başarılı girişte oturum verilerini cihaz hafızasına sakla
                sessionManager.saveSession(body.getToken(), user);
                return Resource.success(user);
            }
            // API hata döndürürse (örn: 401 Unauthorized), hatayı parse et
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            // Bağlantı hatası gibi durumlarda exception'dan mesaj üret
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Kullanıcının çıkış yapmasını sağlar. 
     * Yerel verileri temizler ve Retrofit istemcisini sıfırlar.
     */
    public void logout() {
        sessionManager.clear();
        com.oms.mobile.data.remote.RetrofitClient.reset();
    }

    /**
     * Mevcut bir oturum (token) olup olmadığını kontrol eder.
     */
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    /**
     * Cihazda kayıtlı olan kullanıcı profilini döner.
     */
    public User getCurrentUser() {
        return sessionManager.getUser();
    }
}
