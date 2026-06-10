package com.oms.mobile.ui.common;

import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.oms.mobile.util.Resource;

import java.util.List;

/**
 * ListUiHelper: Liste ekranlarındaki (Müşteri, Ürün vb.) ortak arayüz mantığını yönetir.
 * Verinin yüklenme durumuna göre (Yükleniyor, Boş, Hata, Başarı) 
 * hangi bileşenin (ProgressBar, Boş Yazısı, Liste) görüneceğine karar verir.
 */
public final class ListUiHelper {

    private ListUiHelper() {
    }

    /**
     * Resource durumuna göre UI bileşenlerini otomatik olarak günceller.
     * @param resource Gözlemlenen veri kaynağı (Resource formatında)
     * @param recyclerView Verilerin gösterildiği liste
     * @param emptyText Liste boş olduğunda veya hata oluştuğunda gösterilen yazı
     * @param progressBar Yükleme esnasında gösterilen çubuk
     * @param swipeRefresh Sayfa yenileme bileşeni
     */
    public static <T> void bind(
            Resource<List<T>> resource,
            RecyclerView recyclerView,
            TextView emptyText,
            ProgressBar progressBar,
            SwipeRefreshLayout swipeRefresh
    ) {
        if (resource == null) {
            return;
        }

        // İstek tamamlandığı için (başarılı veya hatalı) yenileme animasyonunu durdur.
        swipeRefresh.setRefreshing(false);

        switch (resource.getStatus()) {
            case LOADING:
                // Veri yüklenirken sadece ProgressBar'ı göster, diğerlerini gizle.
                progressBar.setVisibility(View.VISIBLE);
                emptyText.setVisibility(View.GONE);
                recyclerView.setVisibility(View.GONE);
                break;
            case SUCCESS:
                // Yükleme bitti, ProgressBar'ı gizle.
                progressBar.setVisibility(View.GONE);
                List<T> data = resource.getData();
                
                // Veri listesi boş mu kontrol et.
                boolean empty = data == null || data.isEmpty();
                
                // Eğer liste boşsa "Boş" yazısını göster, doluysa Listeyi (RecyclerView) göster.
                emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
                
                if (empty) {
                    emptyText.setText("Görüntülenecek veri bulunamadı.");
                }
                break;
            case ERROR:
                // Hata oluştuysa ProgressBar'ı gizle, hata mesajını kullanıcıya göster.
                progressBar.setVisibility(View.GONE);
                emptyText.setVisibility(View.VISIBLE);
                emptyText.setText(resource.getMessage());
                recyclerView.setVisibility(View.GONE);
                break;
            default:
                break;
        }
    }
}
