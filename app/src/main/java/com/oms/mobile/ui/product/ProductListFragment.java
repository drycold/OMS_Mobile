package com.oms.mobile.ui.product;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.data.repository.BasketRepository;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.domain.model.StockStatus;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.ui.adapter.ProductAdapter;
import com.oms.mobile.ui.common.ListUiHelper;
import com.oms.mobile.util.Resource;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ürün listesini görüntüleyen ve filtreleme yapan fragment.
 */
public class ProductListFragment extends Fragment implements ProductAdapter.Listener {

    private ProductViewModel viewModel;
    private ProductAdapter adapter;
    private EditText nameFilterEdit;
    private EditText codeFilterEdit;
    private Spinner stockSpinner;
    private BasketRepository basketRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && viewModel != null) {
                    viewModel.loadProducts();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OmsApplication app = (OmsApplication) requireActivity().getApplication();
        basketRepository = app.getBasketRepository();

        viewModel = new ViewModelProvider(
                requireActivity(),
                new ViewModelFactory(() -> new ProductViewModel(app.getProductRepository()))
        ).get(ProductViewModel.class);

        ViewGroup filterLayout = view.findViewById(R.id.filterLayout);
        View filterView = LayoutInflater.from(requireContext())
                .inflate(R.layout.filter_product, filterLayout, false);
        filterLayout.addView(filterView);

        nameFilterEdit = filterView.findViewById(R.id.nameFilterEdit);
        codeFilterEdit = filterView.findViewById(R.id.codeFilterEdit);
        stockSpinner = filterView.findViewById(R.id.stockSpinner);
        stockSpinner.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Tümü", "Stokta", "Stok Yok"}
        ));

        MaterialButton filterButton = filterView.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> applyFilter());

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(this);
        recyclerView.setAdapter(adapter);

        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadProducts());

        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> openForm(null));

        viewModel.getProductsState().observe(getViewLifecycleOwner(), resource -> {
            ListUiHelper.bind(
                    resource,
                    recyclerView,
                    view.findViewById(R.id.emptyText),
                    view.findViewById(R.id.progressBar),
                    swipeRefresh
            );
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                adapter.submitList(resource.getData());
            } else if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                showError(resource.getMessage());
            }
        });

        viewModel.getDeleteState().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                showError(resource.getMessage());
            }
        });

        viewModel.loadProducts();
    }

    private void applyFilter() {
        viewModel.setNameFilter(nameFilterEdit.getText().toString());
        viewModel.setCodeFilter(codeFilterEdit.getText().toString());
        int pos = stockSpinner.getSelectedItemPosition();
        if (pos == 1) {
            viewModel.setStockStatus(StockStatus.IN_STOCK);
        } else if (pos == 2) {
            viewModel.setStockStatus(StockStatus.OUT_OF_STOCK);
        } else {
            viewModel.setStockStatus(null);
        }
        viewModel.loadProducts();
    }

    private void openForm(@Nullable Product product) {
        Intent intent = new Intent(requireContext(), ProductFormActivity.class);
        if (product != null) {
            intent.putExtra(ProductFormActivity.EXTRA_PRODUCT_ID, product.getId());
            intent.putExtra(ProductFormActivity.EXTRA_NAME, product.getName());
            intent.putExtra(ProductFormActivity.EXTRA_CODE, product.getCode());
            intent.putExtra(ProductFormActivity.EXTRA_PRICE, product.getPrice());
            intent.putExtra(ProductFormActivity.EXTRA_STOCK, product.getStock());
        }
        formLauncher.launch(intent);
    }

    private void showError(String message) {
        if (isAdded() && message != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEdit(Product product) {
        openForm(product);
    }

    @Override
    public void onDelete(Product product) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.yes, (d, w) -> viewModel.deleteProduct(product.getId()))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    @Override
    public void onAddToBasket(Product product) {
        executor.execute(() -> {
            Resource<Void> result = basketRepository.addToBasket(product.getId());
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (!isAdded()) {
                        return;
                    }
                    if (result.getStatus() == Resource.Status.SUCCESS) {
                        Toast.makeText(requireContext(), "Sepete eklendi", Toast.LENGTH_SHORT).show();
                    } else {
                        showError(result.getMessage());
                    }
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
    }
}
