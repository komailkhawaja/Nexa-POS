package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProductsActivity extends AppCompatActivity {
    private EditText nameInput;
    private EditText salePriceInput;
    private EditText purchasePriceInput;
    private EditText quantityInput;
    private Spinner categorySpinner;
    private CheckBox taxableCheckBox;
    private ProductAdapter productAdapter;
    private ListView productList;
    private TextView emptyList;
    private ApiClient api;
    private final ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        nameInput = findViewById(R.id.etProductName);
        salePriceInput = findViewById(R.id.etSalePrice);
        purchasePriceInput = findViewById(R.id.etPurchasePrice);
        quantityInput = findViewById(R.id.etQuantity);
        categorySpinner = findViewById(R.id.spProductCategory);
        taxableCheckBox = findViewById(R.id.cbTaxable);
        productList = findViewById(R.id.lvProducts);
        emptyList = findViewById(R.id.tvEmptyProducts);

        ArrayAdapter<CharSequence> categories = ArrayAdapter.createFromResource(
                this, R.array.product_categories, android.R.layout.simple_spinner_item);
        categories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categories);

        api = new ApiClient(this);
        productAdapter = new ProductAdapter(this, products);
        productList.setAdapter(productAdapter);
        productList.setOnItemLongClickListener((parent, view, position, id) -> {
            Product product = productAdapter.getItem(position);
            if (product == null) return true;
            deleteProduct(product);
            return true;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> addProduct());
        findViewById(R.id.btnClearProduct).setOnClickListener(v -> clearForm());
        refreshEmptyState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        api.get("products.php", new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    ArrayList<Product> loaded = Product.listFromJson(body);
                    products.clear();
                    products.addAll(loaded);
                    productAdapter.notifyDataSetChanged();
                    refreshEmptyState();
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }
        });
    }

    private void deleteProduct(Product product) {
        Map<String, String> params = new HashMap<>();
        params.put("action", "delete");
        params.put("id", String.valueOf(product.getId()));
        api.post("products.php", params, new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    ApiClient.Result result = ApiClient.Result.parse(body);
                    Toast.makeText(ProductsActivity.this, result.message,
                            Toast.LENGTH_SHORT).show();
                    loadProducts();
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }
        });
    }

    private void addProduct() {
        String name = nameInput.getText().toString().trim();
        String saleText = salePriceInput.getText().toString().trim();
        String purchaseText = purchasePriceInput.getText().toString().trim();
        String quantityText = quantityInput.getText().toString().trim();
        if (name.isEmpty() || saleText.isEmpty() || purchaseText.isEmpty()
                || quantityText.isEmpty()) {
            showToast(R.string.required_product_fields);
            return;
        }

        try {
            double salePrice = Double.parseDouble(saleText);
            double purchasePrice = Double.parseDouble(purchaseText);
            int quantity = Integer.parseInt(quantityText);
            if (!Double.isFinite(salePrice) || !Double.isFinite(purchasePrice)
                    || salePrice <= 0 || purchasePrice < 0 || quantity < 0) {
                showToast(R.string.invalid_product_values);
                return;
            }
            String category = categorySpinner.getSelectedItem() == null
                    ? "" : categorySpinner.getSelectedItem().toString();
            sendProduct(name, category, salePrice, purchasePrice, quantity,
                    taxableCheckBox.isChecked());
        } catch (NumberFormatException exception) {
            showToast(R.string.invalid_product_values);
        }
    }

    private void sendProduct(String name, String category, double salePrice,
                             double purchasePrice, int quantity, boolean taxable) {
        View addButton = findViewById(R.id.btnAddProduct);
        addButton.setEnabled(false);
        Map<String, String> params = new HashMap<>();
        params.put("action", "add");
        params.put("name", name);
        params.put("category", category);
        params.put("sale_price", String.valueOf(salePrice));
        params.put("purchase_price", String.valueOf(purchasePrice));
        params.put("quantity", String.valueOf(quantity));
        params.put("taxable", String.valueOf(taxable));
        api.post("products.php", params, new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                addButton.setEnabled(true);
                if (isFinishing() || isDestroyed()) return;
                try {
                    ApiClient.Result result = ApiClient.Result.parse(body);
                    Toast.makeText(ProductsActivity.this, result.message,
                            Toast.LENGTH_SHORT).show();
                    if (result.success) {
                        clearForm();
                        loadProducts();
                    }
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }

            @Override
            public void onFailure() {
                addButton.setEnabled(true);
            }
        });
    }

    private void clearForm() {
        nameInput.setText("");
        salePriceInput.setText("");
        purchasePriceInput.setText("");
        quantityInput.setText("");
        taxableCheckBox.setChecked(false);
        if (categorySpinner.getCount() > 0) categorySpinner.setSelection(0);
        nameInput.requestFocus();
    }

    private void refreshEmptyState() {
        boolean empty = productAdapter == null || productAdapter.isEmpty();
        productList.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyList.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void showToast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
