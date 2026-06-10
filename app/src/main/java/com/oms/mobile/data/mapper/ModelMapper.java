package com.oms.mobile.data.mapper;

import com.oms.mobile.data.model.BasketDto;
import com.oms.mobile.data.model.CustomerDto;
import com.oms.mobile.data.model.OrderDto;
import com.oms.mobile.data.model.ProductDto;
import com.oms.mobile.data.model.UserDto;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;
import com.oms.mobile.domain.model.Order;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.domain.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * ModelMapper: Veri katmanı (Data Layer) ile İş mantığı katmanı (Domain Layer) arasındaki köprüdür.
 * API'den gelen DTO nesnelerini, uygulamanın içinde kullanılan Domain modellerine dönüştürür.
 * Bu sayede API yapısı değişse bile uygulamanın geri kalanı bundan etkilenmez.
 */
public final class ModelMapper {

    private ModelMapper() {
        // Yardımcı sınıf olduğu için nesne oluşturulmasını engelliyoruz.
    }

    /**
     * UserDto'yu User domain modeline dönüştürür.
     */
    public static User toUser(UserDto dto) {
        if (dto == null) {
            return null;
        }
        return new User(dto.getId(), dto.getName(), dto.getMail());
    }

    /**
     * ProductDto'yu Product domain modeline dönüştürür.
     * safeString kullanarak null değerlerin boş string olmasını sağlar.
     */
    public static Product toProduct(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        return new Product(
                dto.getId(),
                safeString(dto.getName()),
                safeString(dto.getCode()),
                dto.getPrice(),
                dto.getStock()
        );
    }

    /**
     * Ürün listesini topluca dönüştürür.
     */
    public static List<Product> toProducts(List<ProductDto> list) {
        List<Product> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (ProductDto dto : list) {
            Product product = toProduct(dto);
            if (product != null) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Domain modelini API'ye göndermek üzere DTO'ya dönüştürür (Müşteri için).
     */
    public static CustomerDto toCustomerDto(Customer customer) {
        return new CustomerDto(
                customer.getId(),
                customer.getName(),
                customer.getMail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getType().name()
        );
    }

    /**
     * CustomerDto'yu Customer domain modeline dönüştürür.
     */
    public static Customer toCustomer(CustomerDto dto) {
        if (dto == null) {
            return null;
        }
        return new Customer(
                dto.getId(),
                safeString(dto.getName()),
                dto.getMail(),
                dto.getPhone(),
                dto.getAddress(),
                CustomerType.fromString(dto.getType())
        );
    }

    /**
     * Müşteri listesini topluca dönüştürür.
     */
    public static List<Customer> toCustomers(List<CustomerDto> list) {
        List<Customer> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (CustomerDto dto : list) {
            Customer customer = toCustomer(dto);
            if (customer != null) {
                result.add(customer);
            }
        }
        return result;
    }

    /**
     * Domain modelini API'ye göndermek üzere DTO'ya dönüştürür (Ürün için).
     */
    public static ProductDto toProductDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getCode(),
                product.getPrice(),
                product.getStock()
        );
    }

    /**
     * Sepet DTO'sunu domain modeline dönüştürürken içindeki ürünü de map'ler.
     */
    public static BasketItem toBasketItem(BasketDto dto) {
        if (dto == null) {
            return null;
        }
        return new BasketItem(dto.getId(), dto.getProductId(), toProduct(dto.getProduct()));
    }

    /**
     * Sepet listesini topluca dönüştürür.
     */
    public static List<BasketItem> toBasketItems(List<BasketDto> list) {
        List<BasketItem> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (BasketDto dto : list) {
            BasketItem item = toBasketItem(dto);
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Sipariş DTO'sunu detaylı domain modeline dönüştürür.
     */
    public static Order toOrder(OrderDto dto) {
        if (dto == null) {
            return null;
        }
        return new Order(
                dto.getId(),
                dto.getCustomerId(),
                dto.getProductId(),
                dto.getPrice(),
                dto.getDate(),
                dto.getNote(),
                toCustomer(dto.getCustomer()),
                toProduct(dto.getProduct())
        );
    }

    /**
     * Sipariş listesini topluca dönüştürür.
     */
    public static List<Order> toOrders(List<OrderDto> list) {
        List<Order> result = new ArrayList<>();
        if (list == null) {
            return result;
        }
        for (OrderDto dto : list) {
            Order order = toOrder(dto);
            if (order != null) {
                result.add(order);
            }
        }
        return result;
    }

    /**
     * Null kontrolü yaparak güvenli string döner.
     */
    private static String safeString(String value) {
        return value != null ? value : "";
    }
}
