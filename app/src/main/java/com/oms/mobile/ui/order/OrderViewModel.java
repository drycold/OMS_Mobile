package com.oms.mobile.ui.order;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.oms.mobile.data.repository.BasketRepository;
import com.oms.mobile.data.repository.CustomerRepository;
import com.oms.mobile.data.repository.OrderRepository;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.Order;
import com.oms.mobile.util.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * OrderViewModel: Sipariş süreçlerini (listeleme ve yeni sipariş oluşturma) yöneten sınıftır.
 * Birden fazla repository (Sipariş, Sepet, Müşteri) ile koordineli çalışır.
 */
public class OrderViewModel extends ViewModel {

    private final OrderRepository orderRepository;
    private final BasketRepository basketRepository;
    private final CustomerRepository customerRepository;
    // Arka plan işlemleri için thread havuzu.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Sipariş listesinin durumunu tutar.
    private final MutableLiveData<Resource<List<Order>>> ordersState = new MutableLiveData<>();
    // Sipariş oluşturma ekranı için gerekli müşteri listesini tutar.
    private final MutableLiveData<Resource<List<Customer>>> customersState = new MutableLiveData<>();
    // Sipariş oluşturulacak sepet içeriğini tutar.
    private final MutableLiveData<Resource<List<BasketItem>>> basketState = new MutableLiveData<>();
    // Sipariş oluşturma işleminin sonucunu tutar.
    private final MutableLiveData<Resource<Order>> createState = new MutableLiveData<>();

    public OrderViewModel(OrderRepository orderRepository,
                          BasketRepository basketRepository,
                          CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.basketRepository = basketRepository;
        this.customerRepository = customerRepository;
    }

    public LiveData<Resource<List<Order>>> getOrdersState() {
        return ordersState;
    }

    public LiveData<Resource<List<Customer>>> getCustomersState() {
        return customersState;
    }

    public LiveData<Resource<List<BasketItem>>> getBasketState() {
        return basketState;
    }

    public LiveData<Resource<Order>> getCreateState() {
        return createState;
    }

    /**
     * Geçmiş siparişleri sunucudan yükler.
     */
    public void loadOrders() {
        ordersState.postValue(Resource.loading());
        executor.execute(() -> ordersState.postValue(orderRepository.getOrders()));
    }

    /**
     * Sipariş oluşturma ekranı için gerekli verileri (Müşteriler ve Sepet) paralel olarak yükler.
     */
    public void loadCreateOrderData() {
        customersState.postValue(Resource.loading());
        basketState.postValue(Resource.loading());
        executor.execute(() -> {
            // Müşterileri ve sepet içeriğini çekip ilgili LiveData'lara gönderir.
            customersState.postValue(customerRepository.getCustomers(null, null));
            basketState.postValue(basketRepository.getBasket());
        });
    }

    /**
     * Yeni bir sipariş oluşturma isteği gönderir.
     * @param customerId Siparişi veren müşterinin ID'si.
     * @param items Sipariş edilecek ürünler.
     * @param date Sipariş tarihi.
     * @param note Sipariş notu.
     */
    public void createOrder(int customerId, List<BasketItem> items, String date, String note) {
        // Ön kontrol (Validation)
        if (customerId <= 0) {
            createState.setValue(Resource.error("Müşteri seçilmelidir"));
            return;
        }
        if (items == null || items.isEmpty()) {
            createState.setValue(Resource.error("Sepette ürün bulunmuyor"));
            return;
        }
        if (date == null || date.trim().isEmpty()) {
            createState.setValue(Resource.error("Tarih zorunludur"));
            return;
        }

        createState.postValue(Resource.loading());
        executor.execute(() -> {
            // Arka planda siparişi oluştur ve sonucu yayınla.
            createState.postValue(orderRepository.createOrder(customerId, items, date.trim(), note));
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
