package com.oms.mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.ui.main.MainActivity;
import com.oms.mobile.util.Resource;

/**
 * LoginActivity: Kullanıcının uygulamaya giriş yapmasını sağlayan ekrandır.
 * Kullanıcıdan e-posta ve şifre alır, doğrular ve ana ekrana yönlendirir.
 */
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;
    private TextInputEditText mailEdit;
    private TextInputEditText passwordEdit;
    private View progressBar;
    private MaterialButton loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Eğer kullanıcı zaten giriş yapmışsa (token varsa), doğrudan ana ekranı aç.
        OmsApplication app = (OmsApplication) getApplication();
        if (app.getAuthRepository().isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);

        // UI bileşenlerini XML id'leri ile bağlıyoruz.
        mailEdit = findViewById(R.id.mailEdit);
        passwordEdit = findViewById(R.id.passwordEdit);
        progressBar = findViewById(R.id.progressBar);
        loginButton = findViewById(R.id.loginButton);

        // ViewModel nesnesini, bağımlılıklarını (AuthRepository) enjekte ederek oluşturuyoruz.
        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new LoginViewModel(app.getAuthRepository()))
        ).get(LoginViewModel.class);

        // Giriş işleminin durumunu (Yükleniyor, Başarı, Hata) gözlemliyoruz.
        viewModel.getLoginState().observe(this, this::onLoginStateChanged);

        // Giriş butonuna tıklandığında ViewModel üzerindeki login metodunu çağırıyoruz.
        loginButton.setOnClickListener(v -> viewModel.login(
                mailEdit.getText() != null ? mailEdit.getText().toString() : "",
                passwordEdit.getText() != null ? passwordEdit.getText().toString() : ""
        ));
    }

    /**
     * Giriş isteğinin sonucuna göre arayüzü günceller.
     */
    private void onLoginStateChanged(Resource<?> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.getStatus()) {
            case LOADING:
                // İşlem devam ederken ilerleme çubuğunu göster, butonu devre dışı bırak.
                progressBar.setVisibility(View.VISIBLE);
                loginButton.setEnabled(false);
                break;
            case SUCCESS:
                // Giriş başarılıysa ana ekrana yönlendir.
                progressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);
                openMain();
                break;
            case ERROR:
                // Hata oluştuysa kullanıcıya mesaj göster ve formu tekrar aktif et.
                progressBar.setVisibility(View.GONE);
                loginButton.setEnabled(true);
                Toast.makeText(this, resource.getMessage(), Toast.LENGTH_SHORT).show();
                break;
            default:
                break;
        }
    }

    /**
     * Ana ekranı (MainActivity) başlatır ve mevcut ekranı kapatır.
     */
    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
