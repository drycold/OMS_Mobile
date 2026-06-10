package com.oms.mobile.data.repository;

import com.oms.mobile.data.mapper.ModelMapper;
import com.oms.mobile.data.model.CustomerDto;
import com.oms.mobile.data.remote.ApiService;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;
import com.oms.mobile.util.ApiErrorParser;
import com.oms.mobile.util.Resource;

import java.util.List;

import retrofit2.Response;

/**
 * CustomerRepository: Müşteri verileri ile ilgili ağ ve veri işlemlerini yöneten sınıftır.
 * ViewModel katmanına veri sağlar.
 */
public class CustomerRepository {

    private final ApiService apiService;

    public CustomerRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Filtreleme seçeneklerine göre müşteri listesini getirir.
     * @param name Müşteri adı filtresi
     * @param type Müşteri tipi (Bireysel/Kurumsal) filtresi
     */
    public Resource<List<Customer>> getCustomers(String name, CustomerType type) {
        try {
            String typeParam = type != null ? type.name() : null;
            // API çağrısını gerçekleştirir.
            Response<List<CustomerDto>> response = apiService
                    .getCustomers(emptyToNull(name), typeParam)
                    .execute();
            
            if (response.isSuccessful()) {
                // Başarılı yanıtta DTO listesini domain model listesine çevirir.
                return Resource.success(ModelMapper.toCustomers(response.body()));
            }
            // Başarısız HTTP yanıtını parse eder.
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            // Bağlantı hatalarını yakalar.
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Yeni bir müşteri kaydı oluşturur.
     */
    public Resource<Customer> create(Customer customer) {
        return save(apiService.createCustomer(ModelMapper.toCustomerDto(customer)));
    }

    /**
     * Var olan bir müşterinin bilgilerini günceller.
     */
    public Resource<Customer> update(Customer customer) {
        try {
            Response<CustomerDto> response = apiService
                    .updateCustomer(customer.getId(), ModelMapper.toCustomerDto(customer))
                    .execute();
            return mapCustomerResponse(response);
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * Müşteriyi sistemden siler.
     */
    public Resource<Void> delete(int id) {
        try {
            Response<Void> response = apiService.deleteCustomer(id).execute();
            if (response.isSuccessful()) {
                return Resource.success(null);
            }
            return Resource.error(ApiErrorParser.parse(response));
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    /**
     * API çağrı sonucunu domain modeline çeviren yardımcı metod.
     */
    private Resource<Customer> save(retrofit2.Call<CustomerDto> call) {
        try {
            return mapCustomerResponse(call.execute());
        } catch (Exception e) {
            return Resource.error(ApiErrorParser.fromException(e));
        }
    }

    private Resource<Customer> mapCustomerResponse(Response<CustomerDto> response) {
        if (response.isSuccessful() && response.body() != null) {
            return Resource.success(ModelMapper.toCustomer(response.body()));
        }
        return Resource.error(ApiErrorParser.parse(response));
    }

    /**
     * Boş değerleri API'ye null olarak gönderir.
     */
    private static String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
