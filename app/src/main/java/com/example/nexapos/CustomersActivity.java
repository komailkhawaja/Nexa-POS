package com.example.nexapos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CustomersActivity extends AppCompatActivity {
    public static final String EXTRA_SELECT_MODE = "select_mode";
    public static final String EXTRA_SELECTED_CUSTOMER = "selected_customer";

    private EditText nameInput;
    private EditText phoneInput;
    private EditText addressInput;
    private RadioGroup typeGroup;
    private ListView customerList;
    private TextView emptyList;
    private TextView screenSubtitle;
    private CustomerAdapter customerAdapter;
    private boolean selectMode;
    private ApiClient api;
    private final ArrayList<Customer> customers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        selectMode = getIntent().getBooleanExtra(EXTRA_SELECT_MODE, false);
        nameInput = findViewById(R.id.etCustomerName);
        phoneInput = findViewById(R.id.etPhone);
        addressInput = findViewById(R.id.etAddress);
        typeGroup = findViewById(R.id.rgCustomerType);
        customerList = findViewById(R.id.lvCustomers);
        emptyList = findViewById(R.id.tvEmptyCustomers);
        screenSubtitle = findViewById(R.id.tvCustomerScreenSubtitle);

        screenSubtitle.setText(selectMode
                ? R.string.select_customer_subtitle : R.string.customers_subtitle);
        api = new ApiClient(this);
        customerAdapter = new CustomerAdapter(this, customers);
        customerList.setAdapter(customerAdapter);
        customerList.setOnItemClickListener((parent, view, position, id) -> {
            Customer customer = customerAdapter.getItem(position);
            if (customer == null) return;
            if (selectMode) {
                Intent result = new Intent();
                result.putExtra(EXTRA_SELECTED_CUSTOMER, customer.getName());
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, getString(R.string.customer_selected,
                        customer.getName()), Toast.LENGTH_SHORT).show();
            }
        });
        // Long press opens a context menu (Call Customer). A normal tap still selects
        // the customer when this screen was opened from the Sale screen.
        registerForContextMenu(customerList);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddCustomer).setOnClickListener(v -> addCustomer());
        findViewById(R.id.btnClearCustomer).setOnClickListener(v -> clearForm());
        refreshEmptyState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    private void loadCustomers() {
        api.get("customers.php", new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    ArrayList<Customer> loaded = Customer.listFromJson(body);
                    customers.clear();
                    customers.addAll(loaded);
                    customerAdapter.notifyDataSetChanged();
                    refreshEmptyState();
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }
        });
    }

    private void addCustomer() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            showToast(R.string.required_customer_fields);
            return;
        }
        for (Customer existing : customers) {
            if (existing.getPhone().equals(phone)) {
                showToast(R.string.duplicate_customer_phone);
                return;
            }
        }
        int selectedId = typeGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            showToast(R.string.choose_customer_type);
            return;
        }
        String type = selectedId == R.id.rbWholesale
                ? getString(R.string.customer_type_wholesale)
                : getString(R.string.customer_type_retail);
        sendCustomer(name, phone, address, type);
    }

    private void sendCustomer(String name, String phone, String address, String type) {
        View addButton = findViewById(R.id.btnAddCustomer);
        addButton.setEnabled(false);
        Map<String, String> params = new HashMap<>();
        params.put("name", name);
        params.put("phone", phone);
        params.put("address", address);
        params.put("type", type);
        api.post("customers.php", params, new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                addButton.setEnabled(true);
                if (isFinishing() || isDestroyed()) return;
                try {
                    ApiClient.Result result = ApiClient.Result.parse(body);
                    Toast.makeText(CustomersActivity.this, result.message,
                            Toast.LENGTH_SHORT).show();
                    if (result.success) {
                        clearForm();
                        loadCustomers();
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
        phoneInput.setText("");
        addressInput.setText("");
        typeGroup.check(R.id.rbRetail);
        nameInput.requestFocus();
    }

    // ---- Context menu of a customer row ----

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() != R.id.lvCustomers) return;
        getMenuInflater().inflate(R.menu.menu_customer_context, menu);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        Customer customer = info == null ? null : customerAdapter.getItem(info.position);
        if (customer != null) menu.setHeaderTitle(customer.getName());
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Customer customer = info == null ? null : customerAdapter.getItem(info.position);
        if (customer != null && item.getItemId() == R.id.ctx_call_customer) {
            callCustomer(customer); // opens the dialer
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void callCustomer(Customer customer) {
        Intent dial = new Intent(Intent.ACTION_DIAL,
                Uri.fromParts("tel", customer.getPhone(), null));
        try {
            startActivity(dial);
        } catch (ActivityNotFoundException exception) {
            showToast(R.string.dialer_unavailable);
        }
    }

    private void refreshEmptyState() {
        boolean empty = customerAdapter == null || customerAdapter.isEmpty();
        customerList.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyList.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void showToast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
