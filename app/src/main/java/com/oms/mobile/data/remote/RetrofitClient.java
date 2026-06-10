package com.oms.mobile.data.remote;

import com.oms.mobile.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * RetrofitClient: Uygulamanın ağ iletişimini yöneten Retrofit kütüphanesini yapılandırır.
 * Singleton tasarımı ile uygulama genelinde tek bir API istemcisi oluşturulmasını sağlar.
 */
public final class RetrofitClient {

    private static volatile ApiService apiService;

    private RetrofitClient() {
    }

    /**
     * ApiService nesnesini döner. Eğer henüz oluşturulmamışsa yapılandırır.
     * @param tokenProvider Her isteğe eklenecek olan JWT token'ı sağlayan arayüz.
     */
    public static ApiService getApiService(TokenProvider tokenProvider) {
        if (apiService == null) {
            synchronized (RetrofitClient.class) {
                if (apiService == null) {
                    apiService = buildRetrofit(tokenProvider).create(ApiService.class);
                }
            }
        }
        return apiService;
    }

    /**
     * Oturum kapatıldığında veya hata durumunda istemciyi sıfırlamak için kullanılır.
     */
    public static void reset() {
        apiService = null;
    }

    /**
     * Retrofit ve OkHttpClient yapılandırmasını gerçekleştirir.
     */
    private static Retrofit buildRetrofit(TokenProvider tokenProvider) {
        // Log Interceptor: Giden ve gelen ağ paketlerini konsola yazdırır (Debug için).
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Auth Interceptor: Her ağ isteğinin başına "Authorization: Bearer <token>" bilgisini ekler.
        // Bu sayede her istekte manuel token ekleme zahmetinden kurtuluruz.
        Interceptor authInterceptor = chain -> {
            Request.Builder builder = chain.request().newBuilder();
            String token = tokenProvider.getToken();
            if (token != null && !token.isEmpty()) {
                builder.header("Authorization", "Bearer " + token);
            }
            return chain.proceed(builder.build());
        };

        // Zaman aşımı ve Interceptor'lar OkHttpClient'a eklenir.
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .build();

        // Retrofit nesnesi oluşturulur.
        return new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL) // build.gradle dosyasında tanımlanan base URL
                .client(client)
                .addConverterFactory(GsonConverterFactory.create()) // JSON verisini Java objelerine çevirir.
                .build();
    }

    /**
     * TokenProvider: SessionManager üzerinden token bilgisini çekmek için kullanılan callback arayüzü.
     */
    public interface TokenProvider {
        String getToken();
    }
}
