package com.oms.mobile.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/**
 * ViewModelFactory: ViewModel nesnelerini özelleştirilmiş parametrelerle (örn: Repository) 
 * oluşturmak için kullanılan yardımcı "Fabrika" sınıfıdır.
 * Android'in varsayılan ViewModel yapısı sadece boş constructor kabul ettiği için bu sınıf gereklidir.
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final Creator<?> creator;

    /**
     * Creator arayüzü: ViewModel'in nasıl oluşturulacağını tanımlayan bir "lambda" veya "callback" yapısıdır.
     */
    public interface Creator<T extends ViewModel> {
        T create();
    }

    public ViewModelFactory(Creator<?> creator) {
        this.creator = creator;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        // ViewModel nesnesini bizim verdiğimiz 'creator' üzerinden üretir.
        return (T) creator.create();
    }
}
