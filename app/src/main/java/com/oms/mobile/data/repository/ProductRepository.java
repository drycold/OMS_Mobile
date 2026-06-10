package com.oms.mobile.data.repository;

import com.oms.mobile.data.mapper.ModelMapper;
import com.oms.mobile.data.model.ProductDto;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.domain.model.StockStatus;
import com.oms.mobile.util.ApiErrorParser;
import com.oms.mobile.util.Resource;

import java.util.List;

import retrofit2.Response;

/**
 * ProductRepository: Ürün verileriyle ilgili tüm ağ işlemlerini yönetir.
 * Verileri API'den çeker ve ModelMapper kullanarak Domain modellerine dönüştürür.
 */
public class ProductRepository {

    private final ApiService apiService;

    public ProductRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Filtreleme seçeneklerine göre ürün listesini getirir.
     * @param name Ürün adı filtresi
     * @param code Ürün kodu filtresi
     * @param stockStatus Stok durumu (Stokta/Yok) filtresi
     */
    public Resource<List<Product>> getProducts(String name, String code, StockStatus stockStatus) {
        try {
            String status = stockStatus != null ? stockStatus.name() : null;
            Response<List<ProductDto>> response = apiService
                    .getProducts(emptyToNull(name), emptyToNull(code), status)
                    .execute();
            
            if (response.isSuccessful()) {
                // Ham DTO listesini temiz Domain modellerine çeviriyoruz.
                return Resource.success(ModelMapper.toProducts(response.body()));
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Yeni bir ürün oluşturur.
     */
    public Resource<Product> create(Product product) {
        // Domain modelini API'nin beklediği DTO formatına çevirip gönderiyoruz.
        return save(apiService.createProduct(ModelMapper.toProductDto(product)));
    }

    /**
     * Mevcut bir ürünün bilgilerini günceller.
     */
    public Resource<Product> update(Product product) {
        try {
            Response<ProductDto> response = apiService
                    .updateProduct(product.getId(), ModelMapper.toProductDto(product))
                    .execute();
            return mapProductResponse(response);
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Ürünü ID'sine göre sistemden siler.
     */
    public Resource<Void> delete(int id) {
        try {
            Response<Void> response = apiService.deleteProduct(id).execute();
            if (response.isSuccessful()) {
                return Resource.success(null);
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Kaydetme/Güncelleme işlemlerinde ortak kullanılan yardımcı metod.
     */
    private Resource<Product> save(retrofit2.Call<ProductDto> call) {
        try {
            return mapProductResponse(call.execute());
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * API'den gelen tekil ürün yanıtını başarı durumuna göre map eder.
     */
    private Resource<Product> mapProductResponse(Response<ProductDto> response) {
        if (response.isSuccessful() && response.body() != null) {
            return Resource.success(ModelMapper.toProduct(response.body()));
        }
        return Resource.error(ApiErrorParser.parse(response));
    }

    /**
     * Boş string değerleri API'ye gönderilmemesi için null'a çevirir.
     */
    private static String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
