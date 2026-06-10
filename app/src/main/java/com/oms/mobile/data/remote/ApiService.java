package com.oms.mobile.data.remote;

import com.oms.mobile.data.model.AddBasketRequest;
import com.oms.mobile.data.model.BasketDto;
import com.oms.mobile.data.model.CreateOrderRequest;
import com.oms.mobile.data.model.CustomerDto;
import com.oms.mobile.data.model.LoginRequest;
import com.oms.mobile.data.model.LoginResponse;
import com.oms.mobile.data.model.OrderDto;
import com.oms.mobile.data.model.ProductDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * ApiService: Backend API ile iletişim kurmak için kullanılan Retrofit arayüzüdür.
 * Her metod bir HTTP isteğini temsil eder.
 */
public interface ApiService {

    /**
     * Kullanıcı girişi yapar.
     * @param request E-posta ve şifre içeren istek objesi.
     * @return LoginResponse (Token ve kullanıcı bilgileri).
     */
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    /**
     * Müşterileri listeler. Filtreleme için isim ve tip parametreleri alabilir.
     */
    @GET("customers")
    Call<List<CustomerDto>> getCustomers(
            @Query("name") String name,
            @Query("type") String type
    );

    /**
     * ID'ye göre tek bir müşteri getirir.
     */
    @GET("customers/{id}")
    Call<CustomerDto> getCustomer(@Path("id") int id);

    /**
     * Yeni müşteri oluşturur.
     */
    @POST("customers")
    Call<CustomerDto> createCustomer(@Body CustomerDto request);

    /**
     * Mevcut müşteriyi günceller.
     */
    @PUT("customers/{id}")
    Call<CustomerDto> updateCustomer(@Path("id") int id, @Body CustomerDto request);

    /**
     * Müşteriyi siler.
     */
    @DELETE("customers/{id}")
    Call<Void> deleteCustomer(@Path("id") int id);

    /**
     * Ürünleri listeler. Filtreleme seçenekleri sunar.
     */
    @GET("products")
    Call<List<ProductDto>> getProducts(
            @Query("name") String name,
            @Query("code") String code,
            @Query("stockStatus") String stockStatus
    );

    /**
     * Tek bir ürün detayı getirir.
     */
    @GET("products/{id}")
    Call<ProductDto> getProduct(@Path("id") int id);

    /**
     * Yeni ürün oluşturur.
     */
    @POST("products")
    Call<ProductDto> createProduct(@Body ProductDto request);

    /**
     * Mevcut ürünü günceller.
     */
    @PUT("products/{id}")
    Call<ProductDto> updateProduct(@Path("id") int id, @Body ProductDto request);

    /**
     * Ürünü siler.
     */
    @DELETE("products/{id}")
    Call<Void> deleteProduct(@Path("id") int id);

    /**
     * Mevcut kullanıcının sepetini getirir.
     */
    @GET("basket")
    Call<List<BasketDto>> getBasket();

    /**
     * Sepete ürün ekler.
     */
    @POST("basket")
    Call<Void> addToBasket(@Body AddBasketRequest request);

    /**
     * Sepeti tamamen boşaltır.
     */
    @DELETE("basket")
    Call<Void> clearBasket();

    /**
     * Siparişleri listeler.
     */
    @GET("orders")
    Call<List<OrderDto>> getOrders();

    /**
     * Sepetteki ürünlerden sipariş oluşturur.
     */
    @POST("orders")
    Call<OrderDto> createOrder(@Body CreateOrderRequest request);
}
