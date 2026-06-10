package com.oms.mobile.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.ui.auth.LoginActivity;

/**
 * MainActivity: Uygulamanın ana konteyner ekranıdır.
 * Jetpack Navigation bileşenini kullanarak Fragment'lar (Müşteriler, Ürünler, Sepet, Siparişler)
 * arasında geçiş yapılmasını ve alt navigasyon menüsünü (BottomNavigationView) yönetir.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Kullanıcının oturum açıp açmadığını kontrol eder.
        // Eğer oturum kapalıysa (örneğin uygulama yeni açılmışsa), doğrudan Login ekranına yönlendirir.
        if (!ensureLoggedIn()) {
            return;
        }

        setContentView(R.layout.activity_main);

        // Toolbar (Üst Bar) ayarları
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Navigation Host Fragment: Fragment'ların içinde değiştiği ana alan.
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHost != null) {
            NavController navController = navHost.getNavController();
            // Alt Navigasyon Menüsü (BottomNavigationView) ile Navigation Controller bağlantısı.
            // Bu sayede menüdeki her öğe ilgili Fragment'ı otomatik açar.
            BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
            NavigationUI.setupWithNavController(bottomNav, navController);
            
            // Toolbar başlığının açılan Fragment'a göre otomatik değişmesini sağlar.
            NavigationUI.setupActionBarWithNavController(this, navController);
        }
    }

    /**
     * Sağ üst köşedeki menüyü (çıkış butonu vb.) oluşturur.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    /**
     * Menüdeki bir öğeye tıklandığında çalışır.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Çıkış yap butonuna basıldığında
        if (item.getItemId() == R.id.action_logout) {
            OmsApplication app = (OmsApplication) getApplication();
            // Oturum verilerini temizle
            app.getAuthRepository().logout();
            // Giriş ekranına dön
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Oturum kontrolü yapar. Eğer token yoksa kullanıcıyı dışarı atar.
     * @return boolean Giriş yapılmışsa true, yapılmamışsa false döner.
     */
    private boolean ensureLoggedIn() {
        OmsApplication app = (OmsApplication) getApplication();
        if (!app.getAuthRepository().isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return false;
        }
        return true;
    }
}
