package com.oms.mobile;

import android.app.Application;

import com.oms.mobile.data.local.SessionManager;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.data.remote.RetrofitClient;
import com.oms.mobile.data.repository.AuthRepository;
import com.oms.mobile.data.repository.BasketRepository;
import com.oms.mobile.data.repository.CustomerRepository;
import com.oms.mobile.data.repository.OrderRepository;
import com.oms.mobile.data.repository.ProductRepository;

/**
 * Uygulamanın ana Application sınıfı.
 * Uygulama çalıştığı sürece hayatta kalan global nesnelerin (Repository, Service, Session)
 * merkezidir ve "Dependency Injection" (Bağımlılık Enjeksiyonu) mantığıyla çalışır.
 */
public class OmsApplication extends Application {

    private SessionManager sessionManager;
    private ApiService apiService;
    private AuthRepository authRepository;
    private ProductRepository productRepository;
    private CustomerRepository customerRepository;
    private BasketRepository basketRepository;
    private OrderRepository orderRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            // Güvenli yerel veri saklama (SharedPreferences) için SessionManager başlatılır.
            sessionManager = new SessionManager(this);
            // Uygulama her açıldığında (process başladığında) güvenlik için oturumu temizliyoruz.
            sessionManager.clear();
        } catch (Exception e) {
            throw new RuntimeException("SessionManager başlatılamadı", e);
        }

        // Retrofit kütüphanesini kullanarak API servis arayüzünü oluşturur.
        // sessionManager::getToken metodu, her isteğe Authorization header eklemek için kullanılır.
        apiService = RetrofitClient.getApiService(sessionManager::getToken);

        // Veri işlemlerini (Network/Local) soyutlayan Repository sınıfları başlatılır.
        authRepository = new AuthRepository(apiService, sessionManager);
        productRepository = new ProductRepository(apiService);
        customerRepository = new CustomerRepository(apiService);
        basketRepository = new BasketRepository(apiService);
        orderRepository = new OrderRepository(apiService);
    }

    // Getter metodları ile diğer Activity ve Fragment'lar bu merkezi nesnelere erişebilir.

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public CustomerRepository getCustomerRepository() {
        return customerRepository;
    }

    public BasketRepository getBasketRepository() {
        return basketRepository;
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }
}
