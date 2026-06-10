package com.oms.mobile.ui.customer;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.domain.model.Customer;
import com.oms.mobile.domain.model.CustomerType;
import com.oms.mobile.ui.ViewModelFactory;
import com.oms.mobile.util.Resource;

/**
 * Müşteri ekleme ve düzenleme formu.
 */
public class CustomerFormActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_MAIL = "mail";
    public static final String EXTRA_PHONE = "phone";
    public static final String EXTRA_ADDRESS = "address";
    public static final String EXTRA_TYPE = "type";

    private CustomerViewModel viewModel;
    private int customerId = -1;
    private TextInputEditText nameEdit;
    private TextInputEditText mailEdit;
    private TextInputEditText phoneEdit;
    private TextInputEditText addressEdit;
    private Spinner typeSpinner;
    private MaterialButton saveButton;
    private View progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        OmsApplication app = (OmsApplication) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new CustomerViewModel(app.getCustomerRepository()))
        ).get(CustomerViewModel.class);

        nameEdit = findViewById(R.id.nameEdit);
        mailEdit = findViewById(R.id.mailEdit);
        phoneEdit = findViewById(R.id.phoneEdit);
        addressEdit = findViewById(R.id.addressEdit);
        typeSpinner = findViewById(R.id.typeSpinner);
        saveButton = findViewById(R.id.saveButton);
        progressBar = findViewById(R.id.progressBar);

        typeSpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{getString(R.string.person), getString(R.string.company)}
        ));

        customerId = getIntent().getIntExtra(EXTRA_CUSTOMER_ID, -1);
        if (customerId > 0) {
            setTitle(R.string.edit);
            nameEdit.setText(getIntent().getStringExtra(EXTRA_NAME));
            mailEdit.setText(getIntent().getStringExtra(EXTRA_MAIL));
            phoneEdit.setText(getIntent().getStringExtra(EXTRA_PHONE));
            addressEdit.setText(getIntent().getStringExtra(EXTRA_ADDRESS));
            String type = getIntent().getStringExtra(EXTRA_TYPE);
            typeSpinner.setSelection(CustomerType.COMPANY.name().equals(type) ? 1 : 0);
        } else {
            setTitle(R.string.add);
        }

        viewModel.getSaveState().observe(this, resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    saveButton.setEnabled(false);
                    break;
                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    saveButton.setEnabled(true);
                    setResult(Activity.RESULT_OK);
                    finish();
                    break;
                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    saveButton.setEnabled(true);
                    Toast.makeText(this, resource.getMessage(), Toast.LENGTH_SHORT).show();
                    break;
                default:
                    break;
            }
        });

        saveButton.setOnClickListener(v -> save());
    }

    private void save() {
        CustomerType type = typeSpinner.getSelectedItemPosition() == 1
                ? CustomerType.COMPANY
                : CustomerType.PERSON;

        Customer customer = new Customer(
                customerId > 0 ? customerId : 0,
                textOf(nameEdit),
                textOf(mailEdit),
                textOf(phoneEdit),
                textOf(addressEdit),
                type
        );
        viewModel.saveCustomer(customer, customerId > 0);
    }

    private static String textOf(TextInputEditText edit) {
        return edit.getText() != null ? edit.getText().toString().trim() : "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
