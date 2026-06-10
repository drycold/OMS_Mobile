package com.oms.mobile.ui.basket;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.oms.mobile.data.repository.BasketRepository;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.util.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BasketViewModel: Sepet ekranının veri yönetimini ve iş mantığını yürütür.
 * Sepetteki ürünlerin listelenmesi, temizlenmesi ve toplam tutarın hesaplanması
 * gibi görevleri üstlenir.
 */
public class BasketViewModel extends ViewModel {

    private final BasketRepository repository;
    // Ağ ve veritabanı işlemlerini ana arayüzü kasmadan yapmak için arka plan havuzu.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    // Sepet listesinin durumunu (Yükleniyor/Başarı/Hata) tutan LiveData.
    private final MutableLiveData<Resource<List<BasketItem>>> basketState = new MutableLiveData<>();
    // Silme gibi tek seferlik işlemlerin sonucunu bildiren LiveData.
    private final MutableLiveData<Resource<Void>> actionState = new MutableLiveData<>();

    public BasketViewModel(BasketRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<List<BasketItem>>> getBasketState() {
        return basketState;
    }

    public LiveData<Resource<Void>> getActionState() {
        return actionState;
    }

    /**
     * Güncel sepet içeriğini sunucudan çekmek için isteği başlatır.
     */
    public void loadBasket() {
        basketState.postValue(Resource.loading());
        executor.execute(() -> {
            // Arka planda sepet verisini çek ve sonucu UI'ya ilet.
            basketState.postValue(repository.getBasket());
        });
    }

    /**
     * Sepetteki tüm ürünleri siler ve başarılı olursa listeyi yeniler.
     */
    public void clearBasket() {
        actionState.setValue(Resource.loading());
        executor.execute(() -> {
            Resource<Void> result = repository.clearBasket();
            actionState.postValue(result);
            if (result.getStatus() == Resource.Status.SUCCESS) {
                // Silme başarılıysa listeyi tekrar yükle.
                loadBasket();
            }
        });
    }

    /**
     * Sepetteki tüm ürünlerin birim fiyatlarını toplayarak genel toplamı bulur.
     * @param items Sepetteki ürün listesi.
     * @return Toplam tutar (double).
     */
    public double calculateTotal(List<BasketItem> items) {
        double total = 0.0;
        if (items == null) {
            return 0.0;
        }
        for (BasketItem item : items) {
            if (item.getProduct() != null) {
                total += item.getProduct().getPrice();
            }
        }
        return total;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // ViewModel ömrü bittiğinde arka plan işlerini durdur.
        executor.shutdown();
    }
}
