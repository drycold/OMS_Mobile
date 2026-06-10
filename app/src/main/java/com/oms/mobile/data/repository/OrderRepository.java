package com.oms.mobile.data.repository;

import com.oms.mobile.data.mapper.ModelMapper;
import com.oms.mobile.data.model.CreateOrderRequest;
import com.oms.mobile.data.model.OrderDto;
import com.oms.mobile.data.model.OrderItemRequest;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.domain.model.Order;
import com.oms.mobile.util.ApiErrorParser;
import com.oms.mobile.util.Resource;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;

/**
 * OrderRepository: Sipariş işlemlerini yöneten repository sınıfıdır.
 * Geçmiş siparişleri listeler ve yeni sipariş oluşturma sürecini yönetir.
 */
public class OrderRepository {

    private final ApiService apiService;

    public OrderRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Tüm sipariş geçmişini sunucudan çeker.
     * @return Order listesi içeren Resource objesi.
     */
    public Resource<List<Order>> getOrders() {
        try {
            Response<List<OrderDto>> response = apiService.getOrders().execute();
            if (response.isSuccessful()) {
                // Sunucudan gelen ham DTO verilerini domain modellerine dönüştürüyoruz.
                return Resource.success(ModelMapper.toOrders(response.body()));
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Seçili müşteri ve sepetteki ürünlerle yeni bir sipariş oluşturur.
     * @param customerId Siparişi veren müşterinin ID'si.
     * @param items Sepetteki ürünler (BasketItem listesi).
     * @param date Sipariş tarihi.
     * @param note Sipariş notu.
     */
    public Resource<Order> createOrder(int customerId, List<BasketItem> items, String date, String note) {
        try {
            // Sepetteki ürünleri API'nin beklediği OrderItemRequest formatına dönüştürüyoruz.
            List<OrderItemRequest> orderItems = new ArrayList<>();
            for (BasketItem item : items) {
                double price = item.getProduct() != null ? item.getProduct().getPrice() : 0.0;
                orderItems.add(new OrderItemRequest(item.getProductId(), price));
            }

            // Sipariş isteğini oluşturuyoruz.
            CreateOrderRequest request = new CreateOrderRequest(customerId, orderItems, date, note);
            
            // API'ye sipariş oluşturma isteği gönderiyoruz.
            Response<OrderDto> response = apiService.createOrder(request).execute();
            
            if (response.isSuccessful() && response.body() != null) {
                // Yeni oluşturulan siparişin verisini döndürüyoruz.
                return Resource.success(ModelMapper.toOrder(response.body()));
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }
}
