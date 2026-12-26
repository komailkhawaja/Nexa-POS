package com.example.nexapos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PurchaseActivity extends AppCompatActivity {
    private Spinner productSpinner;
    private EditText quantityInput;
    private EditText priceInput;
    private TextView totalText;
    private TextView stockText;
    private ToggleButton paymentStatusToggle;
    private ApiClient api;
    private ArrayAdapter<String> productAdapter;
    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<String> productNames = new ArrayList<>();
    private String lastPricedName;
    private boolean forcePriceReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase);
        applyCurrency(findViewById(android.R.id.content));
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        productSpinner = findViewById(R.id.spPurchaseProduct);
        quantityInput = findViewById(R.id.etPurchaseQuantity);
        priceInput = findViewById(R.id.etPurchasePrice);
        totalText = findViewById(R.id.tvPurchaseTotal);
        stockText = findViewById(R.id.tvPurchaseStock);
        paymentStatusToggle = findViewById(R.id.togglePaymentStatus);

        api = new ApiClient(this);
        productAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, productNames);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productSpinner.setAdapter(productAdapter);
        productSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(
                position -> updateSelectedProduct(false)));

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateTotal();
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        quantityInput.addTextChangedListener(watcher);
        priceInput.addTextChangedListener(watcher);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCompletePurchase).setOnClickListener(v -> completePurchase());
        updateSelectedProduct(false);
    }

    // Puts the saved currency symbol before every price box.
    private void applyCurrency(View view) {
        if (view instanceof com.google.android.material.textfield.TextInputLayout) {
            com.google.android.material.textfield.TextInputLayout box =
                    (com.google.android.material.textfield.TextInputLayout) view;
            if (box.getPrefixText() != null) box.setPrefixText(AppSettings.currency(this));
        } else if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) applyCurrency(group.getChildAt(i));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        api.getProducts(new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    ArrayList<Product> loaded = Product.listFromJson(body);
                    Object previous = productSpinner.getSelectedItem();
                    products.clear();
                    products.addAll(loaded);
                    productNames.clear();
                    for (Product product : loaded) productNames.add(product.getName());
                    productAdapter.notifyDataSetChanged();
                    if (previous != null) {
                        int index = productNames.indexOf(previous.toString());
                        if (index >= 0) productSpinner.setSelection(index);
                    }
                    updateSelectedProduct(forcePriceReset);
                    forcePriceReset = false;
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }
        });
    }

    private Product findProduct(String name) {
        for (Product product : products) {
            if (product.getName().equalsIgnoreCase(name)) return product;
        }
        return null;
    }

    private Product selectedProduct() {
        Object selected = productSpinner.getSelectedItem();
        return selected == null ? null : findProduct(selected.toString());
    }

    // The price box is refilled only when the product changes (or after a purchase),
    // so a price typed by the user is not overwritten when the list reloads.
    private void updateSelectedProduct(boolean forcePrice) {
        Product product = selectedProduct();
        if (product == null) {
            priceInput.setText("");
            lastPricedName = null;
            stockText.setText(R.string.no_products_available);
        } else {
            if (forcePrice || !product.getName().equals(lastPricedName)) {
                priceInput.setText(String.format(java.util.Locale.US,
                        "%.2f", product.getPurchasePrice()));
                lastPricedName = product.getName();
            }
            stockText.setText(getString(R.string.current_stock, product.getQuantity()));
        }
        updateTotal();
    }

    private void updateTotal() {
        try {
            int quantity = Integer.parseInt(quantityInput.getText().toString().trim());
            double price = Double.parseDouble(priceInput.getText().toString().trim());
            totalText.setText(MoneyFormatter.format(this, quantity * price));
        } catch (NumberFormatException exception) {
            totalText.setText(MoneyFormatter.format(this, 0));
        }
    }

    private void completePurchase() {
        Product product = selectedProduct();
        if (product == null) {
            showToast(R.string.add_products_before_purchase);
            return;
        }
        String quantityValue = quantityInput.getText().toString().trim();
        String priceValue = priceInput.getText().toString().trim();
        if (quantityValue.isEmpty() || priceValue.isEmpty()) {
            showToast(R.string.required_purchase_fields);
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityValue);
            double price = Double.parseDouble(priceValue);
            if (quantity <= 0 || price < 0 || !Double.isFinite(price)
                    || quantity > Integer.MAX_VALUE - product.getQuantity()) {
                showToast(R.string.invalid_purchase_values);
                return;
            }

            double total = Math.round(quantity * price * 100.0) / 100.0;
            String status = paymentStatusToggle.isChecked()
                    ? getString(R.string.payment_status_paid)
                    : getString(R.string.payment_status_unpaid);
            sendPurchase(product, quantity, price, total, status);
        } catch (NumberFormatException exception) {
            showToast(R.string.invalid_purchase_values);
        }
    }

    private void sendPurchase(Product product, int quantity, double price, double total,
                              String status) {
        View saveButton = findViewById(R.id.btnCompletePurchase);
        saveButton.setEnabled(false);
        Map<String, String> params = new HashMap<>();
        params.put("product_name", product.getName());
        params.put("quantity", String.valueOf(quantity));
        params.put("price", String.valueOf(price));
        params.put("total", String.valueOf(total));
        params.put("payment_status", status);
        api.post("purchases.php", params, new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                saveButton.setEnabled(true);
                if (isFinishing() || isDestroyed()) return;
                try {
                    ApiClient.Result result = ApiClient.Result.parse(body);
                    if (result.success) {
                        showToast(result.message + " · "
                                + MoneyFormatter.format(PurchaseActivity.this, total));
                        quantityInput.setText("");
                        updateTotal();
                        forcePriceReset = true;
                    } else {
                        showToast(result.message);
                    }
                    loadProducts();
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }

            @Override
            public void onFailure() {
                saveButton.setEnabled(true);
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showToast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
