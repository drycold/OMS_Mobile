package com.oms.mobile.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.oms.mobile.domain.model.User;

/**
 * SessionManager: Kullanıcı oturum verilerini cihazın güvenli depolama alanında saklar.
 * Android'in EncryptedSharedPreferences kütüphanesini kullanarak verileri AES-256 ile şifreler.
 */
public class SessionManager {

    private static final String PREFS_NAME = "oms_secure_prefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_MAIL = "user_mail";

    private final SharedPreferences prefs;

    public SessionManager(Context context) throws Exception {
        // MasterKey: Şifreleme anahtarını yöneten Android Keystore sistemini kullanır.
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        // Şifrelenmiş SharedPreferences oluşturulur.
        // Bu sayede kök erişimi olan kullanıcılar bile dosyayı düz metin olarak okuyamaz.
        prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    /**
     * Kullanıcı giriş yaptığında token ve temel kullanıcı bilgilerini kaydeder.
     */
    public void saveSession(String token, User user) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putInt(KEY_USER_ID, user.getId())
                .putString(KEY_USER_NAME, user.getName())
                .putString(KEY_USER_MAIL, user.getMail())
                .commit(); // Verilerin hemen yazılmasını sağlar.
    }

    /**
     * Kayıtlı JWT token'ı döndürür.
     */
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    /**
     * SharedPreferences içindeki verilerden bir User objesi oluşturup döndürür.
     */
    public User getUser() {
        int id = prefs.getInt(KEY_USER_ID, -1);
        if (id < 0) {
            return null;
        }
        return new User(
                id,
                prefs.getString(KEY_USER_NAME, ""),
                prefs.getString(KEY_USER_MAIL, "")
        );
    }

    /**
     * Geçerli bir token olup olmadığını kontrol ederek giriş durumunu belirler.
     */
    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    /**
     * Tüm oturum verilerini temizler (Çıkış işlemi).
     */
    public void clear() {
        prefs.edit().clear().apply();
    }
}
