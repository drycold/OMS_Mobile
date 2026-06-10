package com.oms.mobile.data.repository;

import com.oms.mobile.data.mapper.ModelMapper;
import com.oms.mobile.data.model.AddBasketRequest;
import com.oms.mobile.data.model.BasketDto;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.util.ApiErrorParser;
import com.oms.mobile.util.Resource;

import java.util.List;

import retrofit2.Response;

/**
 * BasketRepository: Sepet işlemlerini (ekleme, listeleme, temizleme) yöneten sınıftır.
 * Kullanıcının geçici alışveriş sepeti verilerini backend ile senkronize eder.
 */
public class BasketRepository {

    private final ApiService apiService;

    public BasketRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Mevcut kullanıcının sepetindeki ürünleri getirir.
     * @return BasketItem listesi içeren Resource objesi.
     */
    public Resource<List<BasketItem>> getBasket() {
        try {
            // Retrofit üzerinden sepet verilerini çekiyoruz.
            Response<List<BasketDto>> response = apiService.getBasket().execute();
            if (response.isSuccessful()) {
                // Ham DTO nesnelerini uygulama içinde kullanılan domain modellerine dönüştürüyoruz.
                return Resource.success(ModelMapper.toBasketItems(response.body()));
            }
            // API hata dönerse, hata kodunu anlamlı bir mesaj haline getiriyoruz.
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            // Ağ bağlantısı gibi beklenmedik hataları yakalıyoruz.
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Sepete yeni bir ürün ekler.
     * @param productId Eklenecek ürünün benzersiz kimliği.
     */
    public Resource<Void> addToBasket(int productId) {
        try {
            // Eklenecek ürünü istek gövdesine (Request Body) paketliyoruz.
            Response<Void> response = apiService.addToBasket(new AddBasketRequest(productId)).execute();
            if (response.isSuccessful()) {
                return Resource.success(null);
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Sepetteki tüm ürünleri siler.
     */
    public Resource<Void> clearBasket() {
        try {
            Response<Void> response = apiService.clearBasket().execute();
            if (response.isSuccessful()) {
                return Resource.success(null);
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }
}
