package com.oms.mobile.ui.product;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.oms.mobile.data.repository.ProductRepository;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.domain.model.StockStatus;
import com.oms.mobile.util.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ProductViewModel: Ürün yönetimi (listeleme, ekleme, güncelleme, silme)
 * süreçlerinin iş mantığını (Business Logic) yürüten sınıftır.
 * Arayüzden gelen istekleri alır ve Repository katmanı ile haberleşir.
 */
public class ProductViewModel extends ViewModel {

    private final ProductRepository repository;
    // Ağ ve veritabanı işlemlerini ana arayüzü kasmadan yapmak için arka plan havuzu.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // UI'ın gözlemlediği (Observe) veri akışları.
    private final MutableLiveData<Resource<List<Product>>> productsState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Product>> saveState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> deleteState = new MutableLiveData<>();

    // Arama ve filtreleme için kullanılan geçici değerler.
    private String nameFilter = "";
    private String codeFilter = "";
    private StockStatus stockStatus;

    public ProductViewModel(ProductRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<List<Product>>> getProductsState() {
        return productsState;
    }

    public LiveData<Resource<Product>> getSaveState() {
        return saveState;
    }

    public LiveData<Resource<Void>> getDeleteState() {
        return deleteState;
    }

    public void setNameFilter(String nameFilter) {
        this.nameFilter = nameFilter != null ? nameFilter : "";
    }

    public void setCodeFilter(String codeFilter) {
        this.codeFilter = codeFilter != null ? codeFilter : "";
    }

    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    /**
     * Mevcut filtrelere göre ürün listesini sunucudan çeker.
     */
    public void loadProducts() {
        productsState.postValue(Resource.loading());
        executor.execute(() -> {
            try {
                // Arka planda veriyi çek ve sonucu yayınla.
                productsState.postValue(repository.getProducts(nameFilter, codeFilter, stockStatus));
            } catch (Throwable t) {
                // Beklenmedik hataları yakalar ve kullanıcıya bildirir.
                productsState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Yeni ürün ekler veya mevcut ürünü günceller.
     * @param product İşlem görecek ürün nesnesi.
     * @param isEdit Güncelleme mi yoksa yeni kayıt mı olduğunu belirtir.
     */
    public void saveProduct(Product product, boolean isEdit) {
        // Form verilerini kontrol et.
        if (!validate(product)) {
            return;
        }
        saveState.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                Resource<Product> result = isEdit
                        ? repository.update(product)
                        : repository.create(product);
                saveState.postValue(result);
                // İşlem başarılıysa listeyi otomatik olarak yenile.
                if (result.getStatus() == Resource.Status.SUCCESS) {
                    loadProducts();
                }
            } catch (Throwable t) {
                saveState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Ürünü ID üzerinden siler.
     */
    public void deleteProduct(int id) {
        deleteState.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                Resource<Void> result = repository.delete(id);
                deleteState.postValue(result);
                if (result.getStatus() == Resource.Status.SUCCESS) {
                    loadProducts();
                }
            } catch (Throwable t) {
                deleteState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Kayıt öncesi basit veri doğrulaması (Validation).
     */
    private boolean validate(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            saveState.setValue(Resource.error("Ürün adı zorunludur"));
            return false;
        }
        if (product.getCode() == null || product.getCode().trim().isEmpty()) {
            saveState.setValue(Resource.error("Ürün kodu zorunludur"));
            return false;
        }
        if (product.getPrice() < 0) {
            saveState.setValue(Resource.error("Fiyat negatif olamaz"));
            return false;
        }
        if (product.getStock() < 0) {
            saveState.setValue(Resource.error("Stok negatif olamaz"));
            return false;
        }
        return true;
    }

    /**
     * Hata mesajını kullanıcı dostu hale getirir.
     */
    private static String errorMessage(Throwable t) {
        if (t.getMessage() != null && !t.getMessage().isEmpty()) {
            return t.getMessage();
        }
        return "İşlem sırasında beklenmeyen hata oluştu";
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // ViewModel kapatıldığında arka plan işlemlerini durdur.
        executor.shutdown();
    }
}
