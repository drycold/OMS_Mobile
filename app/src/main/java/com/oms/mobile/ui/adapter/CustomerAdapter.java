package com.oms.mobile.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.oms.mobile.R;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;

import java.util.ArrayList;
import java.util.List;

/**
 * CustomerAdapter: Müşteri listesini RecyclerView üzerinde görüntülemek için kullanılır.
 * Her bir müşteri verisini (Customer) listedeki bir satıra bağlar.
 */
public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    /**
     * Listener: Liste üzerindeki düzenleme ve silme aksiyonlarını
     * Fragment veya Activity'ye bildirmek için kullanılan arayüz.
     */
    public interface Listener {
        void onEdit(Customer customer);
        void onDelete(Customer customer);
    }

    private final List<Customer> items = new ArrayList<>();
    private final Listener listener;

    public CustomerAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Yeni veriyi listeye yükler ve görünümü yeniler.
     */
    public void submitList(List<Customer> customers) {
        items.clear();
        if (customers != null) {
            items.addAll(customers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Satır görünümü için item_customer.xml dosyasını kullanıyoruz.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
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
     * ViewHolder: Satır içerisindeki görsel öğelerin referanslarını tutar.
     */
    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView phoneText;
        private final TextView mailText;
        private final TextView typeText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            phoneText = itemView.findViewById(R.id.phoneText);
            mailText = itemView.findViewById(R.id.mailText);
            typeText = itemView.findViewById(R.id.typeText);

            // Düzenle butonuna tıklama dinleyicisi
            itemView.findViewById(R.id.editButton).setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onEdit(items.get(pos));
                }
            });

            // Sil butonuna tıklama dinleyicisi
            itemView.findViewById(R.id.deleteButton).setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onDelete(items.get(pos));
                }
            });
        }

        /**
         * Müşteri verilerini ilgili TextView'lara yazar.
         */
        void bind(Customer customer) {
            nameText.setText(customer.getName());
            phoneText.setText(customer.getPhone());
            mailText.setText(customer.getMail() != null ? customer.getMail() : "-");
            // Müşteri tipine göre Türkçe metin gösterir.
            typeText.setText(customer.getType() == CustomerType.COMPANY ? "Kurumsal" : "Bireysel");
        }
    }
}
