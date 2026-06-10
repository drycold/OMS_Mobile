package com.oms.mobile.util;

/**
 * Resource: Veri yükleme durumlarını (Yükleniyor, Başarı, Hata) sarmalayan jenerik bir sınıftır.
 * "Single Source of Truth" prensibiyle UI katmanına hem veriyi hem de durum bilgisini aynı anda iletir.
 * @param <T> Taşınan verinin tipi.
 */
public class Resource<T> {

    /**
     * İşlemin olası durumlarını temsil eden enum.
     */
    public enum Status {
        SUCCESS, // İşlem başarıyla tamamlandı
        ERROR,   // İşlem sırasında bir hata oluştu
        LOADING  // İşlem devam ediyor (bekleme durumu)
    }

    private final Status status;
    private final T data;
    private final String message;

    private Resource(Status status, T data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    /**
     * Başarılı bir işlem sonucu oluşturur.
     * @param data Dönen veri.
     */
    public static <T> Resource<T> success(T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    /**
     * Hata durumunda hata mesajı içeren bir nesne oluşturur.
     * @param message Kullanıcıya gösterilecek hata mesajı.
     */
    public static <T> Resource<T> error(String message) {
        return new Resource<>(Status.ERROR, null, message);
    }

    /**
     * İşlemin başladığını bildiren yükleniyor durumu oluşturur.
     */
    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null);
    }

    public Status getStatus() {
        return status;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }
}
