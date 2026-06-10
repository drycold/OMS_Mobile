package com.oms.mobile.ui.basket;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.ui.adapter.BasketAdapter;
import com.oms.mobile.ui.common.ListUiHelper;
import com.oms.mobile.ui.order.CreateOrderActivity;
import com.oms.mobile.util.Resource;

import java.util.List;

/**
 * BasketFragment: Sepet içeriğinin görüntülendiği ekrandır.
 * Kullanıcı eklediği ürünleri listeler, toplam tutarı görür ve sipariş oluşturma sürecine geçer.
 */
public class BasketFragment extends Fragment {

    private BasketViewModel viewModel;
    private BasketAdapter adapter;
    private TextView totalText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Sepet ekranı arayüzünü (fragment_basket.xml) yükler.
        return inflater.inflate(R.layout.fragment_basket, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OmsApplication app = (OmsApplication) requireActivity().getApplication();

        // ViewModel nesnesini oluşturur ve sepet repository'sini enjekte eder.
        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new BasketViewModel(app.getBasketRepository()))
        ).get(BasketViewModel.class);

        // UI bileşenlerini XML id'leri üzerinden bulur.
        totalText = view.findViewById(R.id.totalText);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        // Adaptör kurulumu.
        adapter = new BasketAdapter();
        recyclerView.setAdapter(adapter);

        // "Aşağı çek yenile" özelliği.
        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadBasket());

        // Sepeti tamamen boşaltma butonu.
        MaterialButton clearButton = view.findViewById(R.id.clearButton);
        clearButton.setOnClickListener(v -> confirmClear());

        // Sipariş oluşturma ekranına geçiş butonu.
        MaterialButton createOrderButton = view.findViewById(R.id.createOrderButton);
        createOrderButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CreateOrderActivity.class))
        );

        // Sepet verisindeki değişiklikleri gözlemler.
        viewModel.getBasketState().observe(getViewLifecycleOwner(), resource -> {
            // Liste durumunu (yükleniyor, boş vb.) otomatik yönetir.
            ListUiHelper.bind(
                    resource,
                    recyclerView,
                    view.findViewById(R.id.emptyText),
                    view.findViewById(R.id.progressBar),
                    swipeRefresh
            );
            
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                // Başarılı durumda ürünleri listele ve toplam tutarı güncelle.
                List<BasketItem> items = resource.getData();
                adapter.submitList(items);
                totalText.setText(getString(R.string.total, viewModel.calculateTotal(items)));
            } else if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                // Hata durumunda kullanıcıyı bilgilendir.
                Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Silme gibi tek seferlik aksiyonların sonucunu gözlemler.
        viewModel.getActionState().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Ekran açıldığında güncel sepeti yükle.
        viewModel.loadBasket();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Diğer ekranlardan geri dönüldüğünde (örn: ürün ekleme) sepeti yeniler.
        if (viewModel != null) {
            viewModel.loadBasket();
        }
    }

    /**
     * Sepeti temizlemeden önce kullanıcıdan onay alan bir diyalog penceresi açar.
     */
    private void confirmClear() {
        new AlertDialog.Builder(requireContext())
                .setMessage("Sepeti temizlemek istediğinize emin misiniz?")
                .setPositiveButton(R.string.yes, (d, w) -> viewModel.clearBasket())
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
