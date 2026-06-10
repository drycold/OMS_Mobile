package com.oms.mobile.ui.customer;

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
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.ui.adapter.CustomerAdapter;
import com.oms.mobile.ui.common.ListUiHelper;
import com.oms.mobile.util.Resource;

/**
 * CustomerListFragment: Müşteri listesini görüntüleyen ve filtreleme yapan ekran bölümüdür (Fragment).
 * Bu sınıf, müşterilerin listelenmesi, aranması ve yeni müşteri ekleme süreçlerini koordine eder.
 */
public class CustomerListFragment extends Fragment implements CustomerAdapter.Listener {

    private CustomerViewModel viewModel;
    private CustomerAdapter adapter;
    private EditText nameFilterEdit;
    private Spinner typeSpinner;

    /**
     * formLauncher: Müşteri ekleme/düzenleme ekranından (FormActivity) geri dönüldüğünde
     * eğer işlem başarılıysa listeyi otomatik yenilemek için kullanılan mekanizma.
     */
    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && viewModel != null) {
                    // Kayıt başarılıysa listeyi tekrar yükle.
                    viewModel.loadCustomers();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Fragment'ın görsel tasarımını (layout) yüklüyoruz.
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OmsApplication app = (OmsApplication) requireActivity().getApplication();

        // ViewModel bağlantısını kuruyoruz. Paylaşımlı veri için activity scope'unda oluşturulur.
        viewModel = new ViewModelProvider(
                requireActivity(),
                new ViewModelFactory(() -> new CustomerViewModel(app.getCustomerRepository()))
        ).get(CustomerViewModel.class);

        // Filtreleme alanını (üst kısım) dinamik olarak ekliyoruz.
        ViewGroup filterLayout = view.findViewById(R.id.filterLayout);
        View filterView = LayoutInflater.from(requireContext())
                .inflate(R.layout.filter_customer, filterLayout, false);
        filterLayout.addView(filterView);

        // Filtreleme bileşenlerini tanımlıyoruz.
        nameFilterEdit = filterView.findViewById(R.id.nameFilterEdit);
        typeSpinner = filterView.findViewById(R.id.typeSpinner);
        typeSpinner.setAdapter(new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Tümü", "Bireysel", "Kurumsal"}
        ));

        // Filtrele butonu tıklandığında filtreleri uygula.
        MaterialButton filterButton = filterView.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> applyFilter());

        // Liste (RecyclerView) ayarları.
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CustomerAdapter(this);
        recyclerView.setAdapter(adapter);

        // "Aşağı çek yenile" (Swipe to Refresh) ayarı.
        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadCustomers());

        // Yeni müşteri ekleme butonu (FAB).
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> openForm(null));

        // Müşteri listesi verisini gözlemliyoruz (Data Observation).
        viewModel.getCustomersState().observe(getViewLifecycleOwner(), resource -> {
            // Liste durumunu (Yükleniyor, Boş, Veri Var) yöneten yardımcı metod.
            ListUiHelper.bind(
                    resource,
                    recyclerView,
                    view.findViewById(R.id.emptyText),
                    view.findViewById(R.id.progressBar),
                    swipeRefresh
            );
            
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                // Veri başarıyla geldiyse adaptöre gönder.
                adapter.submitList(resource.getData());
            } else if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                showError(resource.getMessage());
            }
        });

        // Silme işleminin sonucunu gözlemliyoruz.
        viewModel.getDeleteState().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                showError(resource.getMessage());
            }
        });

        // Ekran açıldığında verileri ilk kez yükle.
        viewModel.loadCustomers();
    }

    /**
     * Kullanıcının girdiği filtreleri ViewModel'e aktarır ve listeyi yeniler.
     */
    private void applyFilter() {
        viewModel.setNameFilter(nameFilterEdit.getText().toString());
        int pos = typeSpinner.getSelectedItemPosition();
        if (pos == 1) {
            viewModel.setTypeFilter(CustomerType.PERSON);
        } else if (pos == 2) {
            viewModel.setTypeFilter(CustomerType.COMPANY);
        } else {
            viewModel.setTypeFilter(null);
        }
        viewModel.loadCustomers();
    }

    /**
     * Müşteri form ekranını açar.
     * @param customer Eğer null ise "Yeni Ekle", dolu ise "Düzenle" modunda açar.
     */
    private void openForm(@Nullable Customer customer) {
        Intent intent = new Intent(requireContext(), CustomerFormActivity.class);
        if (customer != null) {
            // Mevcut müşteri bilgilerini yeni ekrana aktar.
            intent.putExtra(CustomerFormActivity.EXTRA_CUSTOMER_ID, customer.getId());
            intent.putExtra(CustomerFormActivity.EXTRA_NAME, customer.getName());
            intent.putExtra(CustomerFormActivity.EXTRA_MAIL, customer.getMail());
            intent.putExtra(CustomerFormActivity.EXTRA_PHONE, customer.getPhone());
            intent.putExtra(CustomerFormActivity.EXTRA_ADDRESS, customer.getAddress());
            intent.putExtra(CustomerFormActivity.EXTRA_TYPE, customer.getType().name());
        }
        formLauncher.launch(intent);
    }

    private void showError(String message) {
        if (isAdded() && message != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    // Adaptörden gelen "Düzenle" tıklama olayı.
    @Override
    public void onEdit(Customer customer) {
        openForm(customer);
    }

    // Adaptörden gelen "Sil" tıklama olayı.
    @Override
    public void onDelete(Customer customer) {
        // Kullanıcıdan silme onayı alıyoruz.
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.yes, (d, w) -> viewModel.deleteCustomer(customer.getId()))
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
