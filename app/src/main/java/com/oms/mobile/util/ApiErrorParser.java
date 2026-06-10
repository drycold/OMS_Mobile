package com.oms.mobile.util;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * ApiErrorParser: Backend'den dönen HTTP hata yanıtlarını (401, 404, 500 vb.) 
 * kullanıcıya gösterilebilecek anlamlı Türkçe mesajlara dönüştürür.
 */
public final class ApiErrorParser {

    private ApiErrorParser() {
    }

    /**
     * Retrofit yanıtını analiz eder ve hata mesajını döndürür.
     * @param response API'den dönen hatalı yanıt nesnesi.
     * @return Kullanıcı dostu hata mesajı.
     */
    public static String parse(Response<?> response) {
        String raw = null;
        try {
            // Sunucudan gelen ham hata metnini okuyoruz.
            ResponseBody body = response.errorBody();
            if (body != null) {
                raw = body.string();
                if (raw != null && !raw.isEmpty()) {
                    return friendlyMessage(response.code(), raw);
                }
            }
        } catch (IOException ignored) {
            // Okuma hatası durumunda sessizce devam edilir.
        }
        return friendlyMessage(response.code(), null);
    }

    /**
     * HTTP durum koduna göre özel mesajlar üretir.
     */
    private static String friendlyMessage(int code, String serverBody) {
        if (code == 401) {
            return "Giriş reddedildi (401). E-posta veya şifreniz hatalı olabilir.";
        }
        if (code == 404) {
            return "İstediğiniz veri bulunamadı (404). Sunucu adresini kontrol edin.";
        }
        if (code >= 500) {
            return "Sunucu kaynaklı bir hata oluştu (500). Lütfen daha sonra tekrar deneyin.";
        }
        // Eğer sunucu özel bir mesaj gönderdiyse onu göster, yoksa genel kod bilgisini ver.
        if (serverBody != null && !serverBody.isEmpty()) {
            return serverBody;
        }
        return "Bir hata oluştu (Kod: " + code + ")";
    }

    /**
     * Uygulama içi exception (istisna) durumlarından mesaj üretir.
     * Genellikle internet bağlantısı yokken veya sunucuya erişilemiyorken kullanılır.
     */
    public static String fromException(Exception e) {
        if (e.getMessage() != null && !e.getMessage().isEmpty()) {
            return e.getMessage();
        }
        return "Bağlantı hatası! Lütfen internetinizi ve sunucu adresini kontrol edin.";
    }
}
