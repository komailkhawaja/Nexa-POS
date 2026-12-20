package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;

public class ReportsActivity extends AppCompatActivity {
    private Spinner reportSpinner;
    private ListView reportList;
    private TextView emptyList;
    private TextView totalLabel;
    private TextView totalAmount;
    private ArrayAdapter<String> reportAdapter;
    private ApiClient api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        api = new ApiClient(this);
        reportSpinner = findViewById(R.id.spReportType);
        reportList = findViewById(R.id.lvReportRows);
        emptyList = findViewById(R.id.tvEmptyReports);
        totalLabel = findViewById(R.id.tvReportTotalLabel);
        totalAmount = findViewById(R.id.tvReportTotal);

        ArrayAdapter<CharSequence> reportTypes = ArrayAdapter.createFromResource(
                this, R.array.report_types, android.R.layout.simple_spinner_item);
        reportTypes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reportSpinner.setAdapter(reportTypes);
        reportAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new ArrayList<>());
        reportList.setAdapter(reportAdapter);
        reportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view,
                                                  int position, long id) {
                refreshReport(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (reportSpinner != null) refreshReport(reportSpinner.getSelectedItemPosition());
    }

    private void refreshReport(int position) {
        if (position == 0) {
            api.get("sales.php", new ReportCallback(position) {
                @Override
                void show(String body) throws JSONException {
                    ArrayList<SaleRecord> sales = SaleRecord.listFromJson(body);
                    ArrayList<String> rows = new ArrayList<>();
                    double total = 0;
                    for (SaleRecord sale : sales) {
                        rows.add(getString(R.string.sale_record_format,
                                sale.getDateTime(), sale.getCustomerName(), sale.getQuantity(),
                                sale.getProductName(), sale.getDiscount(),
                                sale.getPaymentMethod(),
                                MoneyFormatter.format(ReportsActivity.this, sale.getTotal())));
                        total += sale.getTotal();
                    }
                    showRows(rows, R.string.report_sales_total, total);
                }
            });
        } else if (position == 1) {
            api.get("purchases.php", new ReportCallback(position) {
                @Override
                void show(String body) throws JSONException {
                    ArrayList<PurchaseRecord> purchases = PurchaseRecord.listFromJson(body);
                    ArrayList<String> rows = new ArrayList<>();
                    double total = 0;
                    for (PurchaseRecord purchase : purchases) {
                        rows.add(getString(R.string.purchase_record_format,
                                purchase.getDateTime(), purchase.getQuantity(),
                                purchase.getProductName(), purchase.getPaymentStatus(),
                                MoneyFormatter.format(ReportsActivity.this,
                                        purchase.getTotal())));
                        total += purchase.getTotal();
                    }
                    showRows(rows, R.string.report_purchases_total, total);
                }
            });
        } else {
            api.get("products.php", new ReportCallback(position) {
                @Override
                void show(String body) throws JSONException {
                    ArrayList<Product> products = Product.listFromJson(body);
                    ArrayList<String> rows = new ArrayList<>();
                    double total = 0;
                    for (Product product : products) {
                        rows.add(getString(R.string.stock_report_row, product.getName(),
                                product.getCategory(), product.getQuantity(),
                                MoneyFormatter.format(ReportsActivity.this,
                                        product.getPurchasePrice())));
                        total += product.getQuantity() * product.getPurchasePrice();
                    }
                    showRows(rows, R.string.report_stock_total, total);
                }
            });
        }
    }

    private void showRows(ArrayList<String> rows, int labelResource, double total) {
        totalLabel.setText(labelResource);
        totalAmount.setText(MoneyFormatter.format(this, total));
        reportAdapter.clear();
        reportAdapter.addAll(rows);
        reportAdapter.notifyDataSetChanged();
        boolean empty = rows.isEmpty();
        reportList.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyList.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // Ignores a late reply if the user has already picked another report.
    private abstract class ReportCallback implements ApiClient.Callback {
        private final int position;

        ReportCallback(int position) {
            this.position = position;
        }

        abstract void show(String body) throws JSONException;

        @Override
        public void onResponse(String body) {
            if (isFinishing() || isDestroyed()) return;
            if (reportSpinner.getSelectedItemPosition() != position) return;
            try {
                show(body);
            } catch (JSONException exception) {
                api.showBadResponse();
            }
        }
    }
}
