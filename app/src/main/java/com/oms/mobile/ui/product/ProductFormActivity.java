package com.oms.mobile.ui.product;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.oms.mobile.OmsApplication;
import com.oms.mobile.R;
import com.oms.mobile.domain.model.Product;
import com.oms.mobile.ui.ViewModelFactory;

/**
 * Ürün ekleme ve düzenleme formu.
 */
public class ProductFormActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_PRICE = "price";
    public static final String EXTRA_STOCK = "stock";

    private ProductViewModel viewModel;
    private int productId = -1;
    private TextInputEditText nameEdit;
    private TextInputEditText codeEdit;
    private TextInputEditText priceEdit;
    private TextInputEditText stockEdit;
    private MaterialButton saveButton;
    private View progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        OmsApplication app = (OmsApplication) getApplication();
        viewModel = new ViewModelProvider(
                this,
                new ViewModelFactory(() -> new ProductViewModel(app.getProductRepository()))
        ).get(ProductViewModel.class);

        nameEdit = findViewById(R.id.nameEdit);
        codeEdit = findViewById(R.id.codeEdit);
        priceEdit = findViewById(R.id.priceEdit);
        stockEdit = findViewById(R.id.stockEdit);
        saveButton = findViewById(R.id.saveButton);
        progressBar = findViewById(R.id.progressBar);

        productId = getIntent().getIntExtra(EXTRA_PRODUCT_ID, -1);
        if (productId > 0) {
            setTitle(R.string.edit);
            nameEdit.setText(getIntent().getStringExtra(EXTRA_NAME));
            codeEdit.setText(getIntent().getStringExtra(EXTRA_CODE));
            priceEdit.setText(String.valueOf(getIntent().getDoubleExtra(EXTRA_PRICE, 0.0)));
            stockEdit.setText(String.valueOf(getIntent().getIntExtra(EXTRA_STOCK, 0)));
        } else {
            setTitle(R.string.add);
        }

        viewModel.getSaveState().observe(this, resource -> {
            if (resource == null) return;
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
            }
        });

        saveButton.setOnClickListener(v -> save());
    }

    private void save() {
        String name = textOf(nameEdit);
        String code = textOf(codeEdit);
        String priceStr = textOf(priceEdit);
        String stockStr = textOf(stockEdit);

        if (name.isEmpty() || code.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, R.string.empty_list, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            Product product = new Product(productId > 0 ? productId : 0, name, code, price, stock);
            viewModel.saveProduct(product, productId > 0);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_unexpected, Toast.LENGTH_SHORT).show();
        }
    }

    private String textOf(TextInputEditText edit) {
        return edit.getText() != null ? edit.getText().toString().trim() : "";
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
