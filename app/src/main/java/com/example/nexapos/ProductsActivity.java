package com.example.nexapos;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
        applyCurrency(findViewById(android.R.id.content));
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
        // Long press on a row now opens a context menu (Delete Product / Show Details).
        registerForContextMenu(productList);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> addProduct());
        findViewById(R.id.btnClearProduct).setOnClickListener(v -> clearForm());
        refreshEmptyState();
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

    // ---- Context menu of a product row ----

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() != R.id.lvProducts) return;
        getMenuInflater().inflate(R.menu.menu_product_context, menu);
        // The info tells us which row was long-pressed; use its name as the menu title.
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        Product product = info == null ? null : productAdapter.getItem(info.position);
        if (product != null) menu.setHeaderTitle(product.getName());
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Product product = info == null ? null : productAdapter.getItem(info.position);
        if (product == null) return super.onContextItemSelected(item);

        if (item.getItemId() == R.id.ctx_delete_product) {
            deleteProduct(product); // still calls products.php with action = delete
            return true;
        } else if (item.getItemId() == R.id.ctx_show_details) {
            showProductDetails(product);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showProductDetails(Product product) {
        String taxable = getString(product.isTaxable()
                ? R.string.details_taxable_yes : R.string.details_taxable_no);
        Toast.makeText(this, getString(R.string.product_details_format,
                product.getName(), product.getCategory(),
                MoneyFormatter.format(this, product.getSalePrice()),
                MoneyFormatter.format(this, product.getPurchasePrice()),
                product.getQuantity(), taxable), Toast.LENGTH_LONG).show();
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
