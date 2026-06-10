package com.oms.mobile.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.data.repository.BasketRepository;
import com.oms.mobile.domain.model.BasketItem;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.util.Resource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Yeni sipariş oluşturma ekranı.
 */
public class CreateOrderActivity extends AppCompatActivity {

    private OrderViewModel viewModel;
    private Spinner customerSpinner;
    private TextInputEditText dateEdit;
    private TextInputEditText noteEdit;
    private TextView summaryText;
    private MaterialButton submitButton;
    private View progressBar;

    private final List<Customer> customers = new ArrayList<>();
    private List<BasketItem> basketItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_order);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.create_order);
        }

        OmsApplication app = (OmsApplication) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new OrderViewModel(
                        app.getOrderRepository(),
                        app.getBasketRepository(),
                        app.getCustomerRepository()
                ))
        ).get(OrderViewModel.class);

        customerSpinner = findViewById(R.id.customerSpinner);
        dateEdit = findViewById(R.id.dateEdit);
        noteEdit = findViewById(R.id.noteEdit);
        summaryText = findViewById(R.id.summaryText);
        submitButton = findViewById(R.id.submitButton);
        progressBar = findViewById(R.id.progressBar);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        dateEdit.setText(today);

        viewModel.getCustomersState().observe(this, resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                customers.clear();
                if (resource.getData() != null) {
                    customers.addAll(resource.getData());
                }
                List<String> names = new ArrayList<>();
                for (Customer c : customers) {
                    names.add(c.getName());
                }
                customerSpinner.setAdapter(new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        names
                ));
            }
        });

        viewModel.getBasketState().observe(this, resource -> {
            if (resource != null && resource.getStatus() == Resource.Status.SUCCESS) {
                basketItems = resource.getData() != null ? resource.getData() : new ArrayList<>();
                updateSummary();
            } else if (resource != null && resource.getStatus() == Resource.Status.ERROR) {
                Toast.makeText(this, resource.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getCreateState().observe(this, resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    submitButton.setEnabled(false);
                    break;
                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    submitButton.setEnabled(true);
                    clearBasketAfterOrder(app.getBasketRepository());
                    Toast.makeText(this, "Sipariş oluşturuldu", Toast.LENGTH_SHORT).show();
                    finish();
                    break;
                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    submitButton.setEnabled(true);
                    Toast.makeText(this, resource.getMessage(), Toast.LENGTH_SHORT).show();
                    break;
                default:
                    break;
            }
        });

        submitButton.setOnClickListener(v -> submitOrder());
        viewModel.loadCreateOrderData();
    }

    private void updateSummary() {
        StringBuilder sb = new StringBuilder();
        double total = 0.0;
        for (BasketItem item : basketItems) {
            Product p = item.getProduct();
            if (p != null) {
                sb.append("• ").append(p.getName()).append(" - ").append(p.getPrice()).append(" ₺\n");
                total += p.getPrice();
            }
        }
        sb.append("\nToplam: ").append(total).append(" ₺");
        summaryText.setText(sb.toString());
    }

    private void submitOrder() {
        if (customers.isEmpty()) {
            Toast.makeText(this, "Müşteri bulunamadı", Toast.LENGTH_SHORT).show();
            return;
        }
        int index = customerSpinner.getSelectedItemPosition();
        if (index < 0 || index >= customers.size()) {
            Toast.makeText(this, "Müşteri seçin", Toast.LENGTH_SHORT).show();
            return;
        }
        int customerId = customers.get(index).getId();
        String date = dateEdit.getText() != null ? dateEdit.getText().toString().trim() : "";
        String note = noteEdit.getText() != null ? noteEdit.getText().toString().trim() : "";
        viewModel.createOrder(customerId, basketItems, date, note);
    }

    private void clearBasketAfterOrder(BasketRepository basketRepository) {
        new Thread(() -> basketRepository.clearBasket()).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
