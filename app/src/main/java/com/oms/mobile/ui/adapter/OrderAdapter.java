package com.oms.mobile.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.oms.mobile.R;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.Order;
import com.oms.mobile.domain.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * OrderAdapter: Sipariş geçmişini listelemek için kullanılan RecyclerView adaptörüdür.
 * Her bir sipariş verisini (Order) görsel bir listeye dönüştürür.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    // Görüntülenecek siparişlerin listesi
    private final List<Order> items = new ArrayList<>();

    /**
     * Yeni bir sipariş listesini adaptöre aktarır ve listeyi günceller.
     */
    public void submitList(List<Order> orders) {
        items.clear();
        if (orders != null) {
            items.addAll(orders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Liste satır görünümü olarak item_order.xml dosyasını bağlarız.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder: Listenin her bir satırındaki öğelerin referanslarını tutar.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateText;
        private final TextView customerText;
        private final TextView productText;
        private final TextView priceText;
        private final TextView noteText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Görsel bileşenleri XML id'leri üzerinden eşliyoruz.
            dateText = itemView.findViewById(R.id.dateText);
            customerText = itemView.findViewById(R.id.customerText);
            productText = itemView.findViewById(R.id.productText);
            priceText = itemView.findViewById(R.id.priceText);
            noteText = itemView.findViewById(R.id.noteText);
        }

        /**
         * Sipariş verilerini ilgili alanlara yazar.
         */
        void bind(Order order) {
            dateText.setText("Tarih: " + order.getDate());
            
            Customer customer = order.getCustomer();
            customerText.setText("Müşteri: " + (customer != null ? customer.getName() : "-"));
            
            Product product = order.getProduct();
            productText.setText("Ürün: " + (product != null ? product.getName() : "-"));
            
            priceText.setText("Fiyat: " + order.getPrice() + " ₺");
            
            // Eğer sipariş notu varsa gösterir, yoksa o alanı gizler.
            String note = order.getNote();
            if (note != null && !note.isEmpty()) {
                noteText.setText("Not: " + note);
                noteText.setVisibility(View.VISIBLE);
            } else {
                noteText.setVisibility(View.GONE);
            }
        }
    }
}
