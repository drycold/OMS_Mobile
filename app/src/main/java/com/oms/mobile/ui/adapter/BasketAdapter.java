package com.oms.mobile.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.oms.mobile.R;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.domain.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * BasketAdapter: Sepet ekranındaki ürünleri listelemek için kullanılan RecyclerView adaptörüdür.
 * Sepetteki her bir ürünü (BasketItem) görsel bir arayüze (Layout) dönüştürür.
 */
public class BasketAdapter extends RecyclerView.Adapter<BasketAdapter.ViewHolder> {

    // Sepetteki ürünlerin listesi
    private final List<BasketItem> items = new ArrayList<>();

    /**
     * Yeni bir sepet listesini adaptöre yükler ve arayüzü yeniler.
     */
    public void submitList(List<BasketItem> basketItems) {
        items.clear();
        if (basketItems != null) {
            items.addAll(basketItems);
        }
        notifyDataSetChanged(); // Listeyi yeniden çizdirir.
    }

    /**
     * Her bir liste satırı için kullanılacak XML dosyasını (Layout) bağlar.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_basket, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Belirli bir pozisyondaki veriyi ViewHolder'a bağlar (Bind).
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    /**
     * Listedeki toplam öğe sayısını döner.
     */
    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder: Listenin her bir satırındaki görsel bileşenleri (TextView vb.) tutan sınıftır.
     * Bu sayede findViewById işlemi her seferinde tekrar yapılmaz, performans artar.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView priceText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Satır içindeki bileşenleri ID'leri ile buluyoruz.
            nameText = itemView.findViewById(R.id.nameText);
            priceText = itemView.findViewById(R.id.priceText);
        }

        /**
         * Veriyi görsel bileşenlere atar.
         */
        void bind(BasketItem item) {
            Product product = item.getProduct();
            if (product != null) {
                nameText.setText(product.getName());
                priceText.setText(product.getPrice() + " ₺");
            } else {
                // Eğer ürün detayı henüz yüklenmemişse ID bilgisini gösterir.
                nameText.setText("Ürün #" + item.getProductId());
                priceText.setText("-");
            }
        }
    }
}
