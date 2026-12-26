package com.example.nexapos;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

public class SettingsActivity extends AppCompatActivity {
    private EditText shopName, lowStock, discount;
    private Spinner currency;
    private RadioGroup receipt;
    private CheckBox showTax;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));
        ((TextView) findViewById(R.id.tvPlaceholderTitle)).setText(R.string.settings_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        shopName = findViewById(R.id.etShopName);
        lowStock = findViewById(R.id.etLowStock);
        discount = findViewById(R.id.etDiscount);
        currency = findViewById(R.id.spCurrency);
        receipt = findViewById(R.id.rgReceipt);
        showTax = findViewById(R.id.cbShowTax);
        currency.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"Rs", "$"}));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        if (savedInstanceState == null) showSaved(); // keep typed values on rotation
    }

    private void showSaved() {
        shopName.setText(AppSettings.shopName(this));
        lowStock.setText(String.valueOf(AppSettings.lowStock(this)));
        discount.setText(String.valueOf(AppSettings.discount(this)));
        currency.setSelection(AppSettings.currency(this).equals("$") ? 1 : 0);
        String style = AppSettings.get(this).getString("receipt", "Print");
        receipt.check(style.equals("Share") ? R.id.rbShare
                : style.equals("None") ? R.id.rbNone : R.id.rbPrint);
        showTax.setChecked(AppSettings.get(this).getBoolean("show_tax", false));
    }

    // Returns -1 when the box does not hold a whole number.
    private int number(EditText box) {
        try {
            return Integer.parseInt(box.getText().toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void save() {
        String name = shopName.getText().toString().trim();
        int limit = number(lowStock);
        int percent = number(discount);
        if (name.isEmpty()) { shopName.setError("Enter the shop name"); return; }
        if (limit < 1) { lowStock.setError("Limit must be at least 1"); return; }
        if (percent < 0 || percent > 100) { discount.setError("Enter 0 to 100"); return; }
        int checked = receipt.getCheckedRadioButtonId();
        String style = checked == R.id.rbShare ? "Share" : checked == R.id.rbNone ? "None" : "Print";
        AppSettings.get(this).edit()
                .putString("shop_name", name)
                .putString("currency", currency.getSelectedItem().toString())
                .putInt("low_stock", limit)
                .putInt("discount", percent)
                .putString("receipt", style)
                .putBoolean("show_tax", showTax.isChecked())
                .apply();
        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
    }
}
