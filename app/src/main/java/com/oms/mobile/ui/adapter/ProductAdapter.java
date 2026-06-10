package com.oms.mobile.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.oms.mobile.R;
import com.oms.mobile.domain.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * ProductAdapter: Ürün listesini RecyclerView üzerinde görüntülemek için kullanılır.
 * Her bir ürün verisini (Product) listedeki bir satıra bağlar ve etkileşimleri yönetir.
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    /**
     * Listener: Liste üzerindeki düzenleme, silme ve sepete ekleme aksiyonlarını
     * Fragment veya Activity'ye bildirmek için kullanılan arayüz.
     */
    public interface Listener {
        void onEdit(Product product);
        void onDelete(Product product);
        void onAddToBasket(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Yeni ürün listesini adaptöre yükler ve görünümü yeniler.
     */
    public void submitList(List<Product> products) {
        items.clear();
        if (products != null) {
            items.addAll(products);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Satır görünümü için item_product.xml dosyasını kullanıyoruz.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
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
        private final TextView codeText;
        private final TextView priceText;
        private final TextView stockText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            codeText = itemView.findViewById(R.id.codeText);
            priceText = itemView.findViewById(R.id.priceText);
            stockText = itemView.findViewById(R.id.stockText);

            // Sepete ekle butonu
            itemView.findViewById(R.id.basketButton).setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onAddToBasket(items.get(pos));
                }
            });

            // Düzenle butonu
            itemView.findViewById(R.id.editButton).setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onEdit(items.get(pos));
                }
            });

            // Sil butonu
            itemView.findViewById(R.id.deleteButton).setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onDelete(items.get(pos));
                }
            });
        }

        /**
         * Ürün verilerini ilgili TextView'lara yazar.
         */
        void bind(Product product) {
            nameText.setText(product.getName());
            codeText.setText("Kod: " + product.getCode());
            priceText.setText("Fiyat: " + product.getPrice() + " ₺");
            stockText.setText("Stok: " + product.getStock());
        }
    }
}
