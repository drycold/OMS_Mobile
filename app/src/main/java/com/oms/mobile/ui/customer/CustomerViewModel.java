package com.oms.mobile.ui.customer;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.oms.mobile.data.repository.CustomerRepository;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;
import com.oms.mobile.util.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 * CustomerViewModel: Müşteri yönetimi (listeleme, ekleme, güncelleme, silme) 
 * süreçlerinin iş mantığını yürüten sınıftır.
 */
public class CustomerViewModel extends ViewModel {

    // Basit bir e-posta formatı kontrolü için düzenli ifade (Regex).
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final CustomerRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // UI katmanının gözlemlediği veri akışları (LiveData).
    private final MutableLiveData<Resource<List<Customer>>> customersState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Customer>> saveState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> deleteState = new MutableLiveData<>();

    // Filtreleme kriterleri
    private String nameFilter = "";
    private CustomerType typeFilter;

    public CustomerViewModel(CustomerRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<List<Customer>>> getCustomersState() {
        return customersState;
    }

    public LiveData<Resource<Customer>> getSaveState() {
        return saveState;
    }

    public LiveData<Resource<Void>> getDeleteState() {
        return deleteState;
    }

    public void setNameFilter(String nameFilter) {
        this.nameFilter = nameFilter != null ? nameFilter : "";
    }

    public void setTypeFilter(CustomerType typeFilter) {
        this.typeFilter = typeFilter;
    }

    /**
     * Mevcut filtrelere göre müşteri listesini API'den yükler.
     */
    public void loadCustomers() {
        customersState.postValue(Resource.loading());
        executor.execute(() -> {
            try {
                // Arka planda veriyi çek ve sonucu yayınla.
                customersState.postValue(repository.getCustomers(nameFilter, typeFilter));
            } catch (Throwable t) {
                customersState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Müşteriyi kaydeder veya günceller.
     * @param customer Kaydedilecek müşteri objesi.
     * @param isEdit Eğer true ise güncelleme, false ise yeni kayıt işlemidir.
     */
    public void saveCustomer(Customer customer, boolean isEdit) {
        // Form verilerini doğrula.
        if (!validate(customer)) {
            return;
        }

        saveState.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                Resource<Customer> result = isEdit
                        ? repository.update(customer)
                        : repository.create(customer);
                
                saveState.postValue(result);
                // Eğer işlem başarılıysa listeyi otomatik olarak yenile.
                if (result.getStatus() == Resource.Status.SUCCESS) {
                    loadCustomers();
                }
            } catch (Throwable t) {
                saveState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Müşteriyi ID üzerinden siler.
     */
    public void deleteCustomer(int id) {
        deleteState.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                Resource<Void> result = repository.delete(id);
                deleteState.postValue(result);
                if (result.getStatus() == Resource.Status.SUCCESS) {
                    loadCustomers();
                }
            } catch (Throwable t) {
                deleteState.postValue(Resource.error(errorMessage(t)));
            }
        });
    }

    /**
     * Kayıt öncesi veri doğrulaması (Validation) yapar.
     */
    private boolean validate(Customer customer) {
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            saveState.setValue(Resource.error("Ad zorunludur"));
            return false;
        }
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            saveState.setValue(Resource.error("Telefon zorunludur"));
            return false;
        }
        if (customer.getType() == null) {
            saveState.setValue(Resource.error("Müşteri tipi seçilmelidir"));
            return false;
        }
        String mail = customer.getMail();
        if (mail != null && !mail.isEmpty() && !EMAIL_PATTERN.matcher(mail).matches()) {
            saveState.setValue(Resource.error("Geçersiz e-posta formatı"));
            return false;
        }
        return true;
    }

    private static String errorMessage(Throwable t) {
        if (t.getMessage() != null && !t.getMessage().isEmpty()) {
            return t.getMessage();
        }
        return "İşlem sırasında beklenmeyen hata oluştu";
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
