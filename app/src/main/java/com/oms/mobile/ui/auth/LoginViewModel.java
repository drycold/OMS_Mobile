package com.oms.mobile.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.oms.mobile.data.repository.AuthRepository;
import com.oms.mobile.domain.model.User;
import com.oms.mobile.util.Resource;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LoginViewModel: Giriş ekranının iş mantığını (Business Logic) yürüten sınıftır.
 * Arayüzden (Activity) gelen verileri işler, Repository üzerinden sunucuya gönderir
 * ve sonuçları "Observable" (gözlemlenebilir) LiveData üzerinden geri bildirir.
 */
public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    // Arka plan işlemleri için tek bir thread (iş parçacığı) havuzu kullanıyoruz.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    // UI'ın gözlemlediği, giriş işleminin güncel durumunu tutan veri kapsayıcısı.
    private final MutableLiveData<Resource<User>> loginState = new MutableLiveData<>();

    public LoginViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    /**
     * UI katmanının (LoginActivity) durumu dinlemesi için sunulan metod.
     */
    public LiveData<Resource<User>> getLoginState() {
        return loginState;
    }

    /**
     * Kullanıcı girişi işlemini başlatır.
     * @param mail Kullanıcının girdiği e-posta.
     * @param password Kullanıcının girdiği şifre.
     */
    public void login(String mail, String password) {
        // Basit bir ön kontrol (Validation) yapıyoruz.
        if (mail == null || mail.trim().isEmpty() || password == null || password.isEmpty()) {
            loginState.setValue(Resource.error("E-posta ve şifre zorunludur"));
            return;
        }

        // Durumu "Yükleniyor" olarak güncelliyoruz (UI'da ProgressBar döner).
        loginState.setValue(Resource.loading());
        
        // Ağ isteğini ana thread'i (UI Thread) bloke etmemek için arka planda yapıyoruz.
        executor.execute(() -> {
            Resource<User> result = authRepository.login(mail.trim(), password);
            // Sonucu ana thread'e geri gönderiyoruz (postValue thread-safe'tir).
            loginState.postValue(result);
        });
    }

    /**
     * ViewModel yok edildiğinde (Activity kapandığında) çalışan temizlik metodu.
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        // Bekleyen işlemleri durdurmak için executor'ı kapatıyoruz.
        executor.shutdown();
    }
}
