package com.example.nexapos;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SaleActivity extends AppCompatActivity {
    private static final int REQUEST_CUSTOMER = 41;

    private Spinner productSpinner;
    private EditText quantityInput;
    private RadioGroup paymentGroup;
    private SeekBar discountSeekBar;
    private TextView priceText;
    private TextView stockText;
    private TextView discountText;
    private TextView totalText;
    private TextView customerText;
    private String selectedCustomer;
    private ApiClient api;
    private ArrayAdapter<String> productAdapter;
    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<String> productNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        productSpinner = findViewById(R.id.spSaleProduct);
        quantityInput = findViewById(R.id.etSaleQuantity);
        paymentGroup = findViewById(R.id.rgPaymentMethod);
        discountSeekBar = findViewById(R.id.sbDiscount);
        priceText = findViewById(R.id.tvSaleUnitPrice);
        stockText = findViewById(R.id.tvSaleStock);
        discountText = findViewById(R.id.tvDiscountValue);
        totalText = findViewById(R.id.tvSaleTotal);
        customerText = findViewById(R.id.tvSelectedCustomer);

        api = new ApiClient(this);
        productAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, productNames);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productSpinner.setAdapter(productAdapter);
        productSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(
                position -> updateSelectedProduct()));

        paymentGroup.check(R.id.rbPaymentCash);
        discountSeekBar.setMax(100);
        discountSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                discountText.setText(getString(R.string.discount_percent, progress));
                updateTotal();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        if (savedInstanceState == null) discountSeekBar.setProgress(AppSettings.discount(this));
        quantityInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateTotal();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSelectCustomer).setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomersActivity.class);
            intent.putExtra(CustomersActivity.EXTRA_SELECT_MODE, true);
            startActivityForResult(intent, REQUEST_CUSTOMER);
        });
        findViewById(R.id.btnCompleteSale).setOnClickListener(v -> completeSale());

        if (savedInstanceState != null) {
            selectedCustomer = savedInstanceState.getString(
                    CustomersActivity.EXTRA_SELECTED_CUSTOMER);
        }
        updateCustomerLabel();
        updateSelectedProduct();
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
                    updateSelectedProduct();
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

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(CustomersActivity.EXTRA_SELECTED_CUSTOMER, selectedCustomer);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CUSTOMER && resultCode == Activity.RESULT_OK && data != null) {
            selectedCustomer = data.getStringExtra(CustomersActivity.EXTRA_SELECTED_CUSTOMER);
            updateCustomerLabel();
        }
    }

    private Product selectedProduct() {
        Object selected = productSpinner.getSelectedItem();
        return selected == null ? null : findProduct(selected.toString());
    }

    private void updateSelectedProduct() {
        Product product = selectedProduct();
        if (product == null) {
            priceText.setText(R.string.no_products_available);
            stockText.setText(R.string.add_products_before_sale);
        } else {
            priceText.setText(MoneyFormatter.format(this, product.getSalePrice()));
            stockText.setText(getString(R.string.available_stock, product.getQuantity()));
        }
        updateTotal();
    }

    private void updateCustomerLabel() {
        String name = selectedCustomer == null || selectedCustomer.trim().isEmpty()
                ? getString(R.string.customer_walk_in) : selectedCustomer;
        customerText.setText(getString(R.string.selected_customer, name));
    }

    private void updateTotal() {
        Product product = selectedProduct();
        int quantity = parseQuantity();
        int discount = discountSeekBar == null ? 0 : discountSeekBar.getProgress();
        double price = product == null ? 0 : product.getSalePrice();
        double total = quantity * price * (1 - discount / 100.0);
        totalText.setText(MoneyFormatter.format(this, total));
    }

    private int parseQuantity() {
        try {
            return Integer.parseInt(quantityInput.getText().toString().trim());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private void completeSale() {
        Product product = selectedProduct();
        if (product == null) {
            showToast(R.string.add_products_before_sale);
            return;
        }
        String quantityValue = quantityInput.getText().toString().trim();
        if (quantityValue.isEmpty()) {
            showToast(R.string.enter_sale_quantity);
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityValue);
        } catch (NumberFormatException exception) {
            showToast(R.string.invalid_sale_quantity);
            return;
        }
        if (quantity <= 0) {
            showToast(R.string.invalid_sale_quantity);
            return;
        }
        int paymentId = paymentGroup.getCheckedRadioButtonId();
        if (paymentId == -1) {
            showToast(R.string.choose_payment_method);
            return;
        }

        RadioButton paymentButton = findViewById(paymentId);
        int discount = discountSeekBar.getProgress();
        double total = Math.round(quantity * product.getSalePrice()
                * (1 - discount / 100.0) * 100.0) / 100.0;
        String customerName = selectedCustomer == null
                ? getString(R.string.customer_walk_in) : selectedCustomer;
        sendSale(product, customerName, quantity, discount, total,
                paymentButton.getText().toString());
    }

    private void sendSale(Product product, String customerName, int quantity, int discount,
                          double total, String paymentMethod) {
        View saleButton = findViewById(R.id.btnCompleteSale);
        saleButton.setEnabled(false);
        Map<String, String> params = new HashMap<>();
        params.put("product_name", product.getName());
        params.put("customer_name", customerName);
        params.put("quantity", String.valueOf(quantity));
        params.put("price", String.valueOf(product.getSalePrice()));
        params.put("discount", String.valueOf(discount));
        params.put("total", String.valueOf(total));
        params.put("payment_method", paymentMethod);
        api.post("sales.php", params, new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                saleButton.setEnabled(true);
                if (isFinishing() || isDestroyed()) return;
                try {
                    ApiClient.Result result = ApiClient.Result.parse(body);
                    if (result.success) {
                        showToast(result.message + " · "
                                + MoneyFormatter.format(SaleActivity.this, total));
                        quantityInput.setText("");
                        discountSeekBar.setProgress(AppSettings.discount(SaleActivity.this));
                        updateTotal();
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
                saleButton.setEnabled(true);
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
