package com.oms.mobile.ui.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.ui.adapter.OrderAdapter;
import com.oms.mobile.ui.common.ListUiHelper;
import com.oms.mobile.util.Resource;

/**
 * Sipariş listesini görüntüleyen fragment.
 */
public class OrderListFragment extends Fragment {

    private OrderViewModel viewModel;
    private OrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);

        // Bu ekranda ekleme ve filtreleme şimdilik kapalı
        View fabAdd = view.findViewById(R.id.fabAdd);
        if (fabAdd != null) fabAdd.setVisibility(View.GONE);

        View filterLayout = view.findViewById(R.id.filterLayout);
        if (filterLayout != null) filterLayout.setVisibility(View.GONE);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OmsApplication app = (OmsApplication) requireActivity().getApplication();

        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new OrderViewModel(
                        app.getOrderRepository(),
                        app.getBasketRepository(),
                        app.getCustomerRepository()
                ))
        ).get(OrderViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter();
        recyclerView.setAdapter(adapter);

        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadOrders());

        viewModel.getOrdersState().observe(getViewLifecycleOwner(), resource -> {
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
                Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.loadOrders();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadOrders();
        }
    }
}
