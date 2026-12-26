package com.example.nexapos;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private static final int CHART_BUCKETS = 8;

    private ApiClient api;
    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<SaleRecord> sales = new ArrayList<>();
    private ArrayList<PurchaseRecord> purchases = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));
        api = new ApiClient(this);

        // The toolbar in the header carries the options menu (three dots).
        setSupportActionBar(findViewById(R.id.dashboardToolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // LoginActivity passes the username with putExtra(); read it back here.
        // The Toast is shown only on a fresh start, not again after a rotation.
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        if (savedInstanceState == null && username != null) {
            Toast.makeText(this, getString(R.string.welcome_user, username),
                    Toast.LENGTH_SHORT).show();
        }

        open(R.id.cardProducts, ProductsActivity.class);
        open(R.id.cardCustomers, CustomersActivity.class);
        open(R.id.cardSale, SaleActivity.class);
        open(R.id.cardPurchase, PurchaseActivity.class);
        open(R.id.cardReports, ReportsActivity.class);
        open(R.id.btnDashboardNewSale, SaleActivity.class);
        open(R.id.btnDashboardNewPurchase, PurchaseActivity.class);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
        loadDashboardData();
    }

    // The dashboard numbers come from the same four API files as the other screens.
    private void loadDashboardData() {
        api.get("products.php", new DashboardCallback() {
            @Override void store(String body) throws JSONException {
                products = Product.listFromJson(body);
            }
        });
        api.get("customers.php", new DashboardCallback() {
            @Override void store(String body) throws JSONException {
                customers = Customer.listFromJson(body);
            }
        });
        api.get("sales.php", new DashboardCallback() {
            @Override void store(String body) throws JSONException {
                sales = SaleRecord.listFromJson(body);
            }
        });
        api.get("purchases.php", new DashboardCallback() {
            @Override void store(String body) throws JSONException {
                purchases = PurchaseRecord.listFromJson(body);
            }
        });
    }

    private abstract class DashboardCallback implements ApiClient.Callback {
        abstract void store(String body) throws JSONException;

        @Override
        public void onResponse(String body) {
            if (isFinishing() || isDestroyed()) return;
            try {
                store(body);
                refreshDashboard();
            } catch (JSONException exception) {
                api.showBadResponse();
            }
        }
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private double getTodaysSales() {
        double total = 0;
        for (SaleRecord sale : sales) {
            if (sale.getDateTime().startsWith(today())) total += sale.getTotal();
        }
        return total;
    }

    private int getTodaysSaleCount() {
        int count = 0;
        for (SaleRecord sale : sales) {
            if (sale.getDateTime().startsWith(today())) count++;
        }
        return count;
    }

    private int getLowStockCount() {
        int count = 0;
        for (Product product : products) {
            if (product.getQuantity() <= AppSettings.lowStock(this)) count++;
        }
        return count;
    }

    private void open(int viewId, Class<?> target) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v ->
                    startActivity(new Intent(DashboardActivity.this, target)));
        }
    }

    // ---- Options menu: Settings, Help, Shop Location, Logout, About ----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.menu_help) {
            startActivity(new Intent(this, HelpActivity.class));
        } else if (id == R.id.menu_shop_location) {
            startActivity(new Intent(this, ShopLocationActivity.class));
        } else if (id == R.id.menu_logout) {
            logout();
        } else if (id == R.id.menu_about) {
            showAbout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // Back to the login screen; the flags clear the old screens so Back cannot return here.
    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Toast with the app name and the version written in build.gradle (versionName).
    @SuppressWarnings("deprecation")
    private void showAbout() {
        String version = "?";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) {
            // keep "?"
        }
        Toast.makeText(this, getString(R.string.about_message,
                getString(R.string.app_name), version), Toast.LENGTH_LONG).show();
    }

    private void refreshDashboard() {
        ((TextView) findViewById(R.id.tvTodaySales)).setText(
                MoneyFormatter.format(this, getTodaysSales()));
        ((TextView) findViewById(R.id.tvSalesCount)).setText(
                getResources().getQuantityString(R.plurals.sales_count,
                        getTodaysSaleCount(), getTodaysSaleCount()));
        ((TextView) findViewById(R.id.tvProductsCount)).setText(
                String.valueOf(products.size()));
        ((TextView) findViewById(R.id.tvCustomersCount)).setText(
                String.valueOf(customers.size()));
        ((TextView) findViewById(R.id.tvLowStockCount)).setText(
                getString(R.string.low_stock_count, getLowStockCount()));
        populateSalesChart();
        populateRecentActivity();
    }

    private void populateSalesChart() {
        LinearLayout chartBars = findViewById(R.id.chartBars);
        TextView emptyChart = findViewById(R.id.tvChartEmpty);
        chartBars.removeAllViews();

        double[] totals = new double[CHART_BUCKETS];
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        for (SaleRecord sale : sales) {
            if (!sale.getDateTime().startsWith(today)) continue;
            try {
                Date saleDate = parser.parse(sale.getDateTime());
                if (saleDate == null) continue;
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(saleDate);
                int bucket = Math.min(CHART_BUCKETS - 1,
                        calendar.get(Calendar.HOUR_OF_DAY) / 3);
                totals[bucket] += sale.getTotal();
            } catch (ParseException ignored) {
                // A malformed legacy record is skipped rather than breaking the dashboard.
            }
        }

        double max = 0;
        for (double value : totals) max = Math.max(max, value);
        int maxHeight = (int) getResources().getDimension(R.dimen.dashboard_chart_bar_max);
        int minHeight = (int) getResources().getDimension(R.dimen.dashboard_chart_bar_min);
        int gap = (int) getResources().getDimension(R.dimen.dashboard_chart_bar_gap);
        float radius = getResources().getDimension(R.dimen.dashboard_chart_bar_radius);

        for (int i = 0; i < CHART_BUCKETS; i++) {
            View bar = new View(this);
            int height = max == 0 ? minHeight
                    : Math.max(minHeight, (int) (maxHeight * totals[i] / max));
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(0, height, 1f);
            if (i < CHART_BUCKETS - 1) params.setMarginEnd(gap);
            bar.setLayoutParams(params);
            GradientDrawable background = new GradientDrawable();
            background.setColor(getColor(i == CHART_BUCKETS - 1
                    ? R.color.nexa_amber : R.color.nexa_chart_green));
            background.setCornerRadius(radius);
            bar.setBackground(background);
            chartBars.addView(bar);
        }
        emptyChart.setVisibility(max == 0 ? View.VISIBLE : View.GONE);
    }

    private void populateRecentActivity() {
        List<ActivityLine> entries = new ArrayList<>();
        for (SaleRecord sale : sales) {
            entries.add(new ActivityLine(sale.getDateTime(), getString(
                    R.string.recent_sale_format, sale.getCustomerName(),
                    sale.getProductName(), MoneyFormatter.format(this, sale.getTotal()))));
        }
        for (PurchaseRecord purchase : purchases) {
            entries.add(new ActivityLine(purchase.getDateTime(), getString(
                    R.string.recent_purchase_format, purchase.getProductName(),
                    purchase.getQuantity(), MoneyFormatter.format(this, purchase.getTotal()))));
        }
        Collections.sort(entries, (left, right) ->
                right.dateTime.compareTo(left.dateTime));

        TextView recent = findViewById(R.id.tvRecentActivity);
        if (entries.isEmpty()) {
            recent.setText(R.string.no_recent_activity);
            return;
        }

        StringBuilder text = new StringBuilder();
        int count = Math.min(3, entries.size());
        for (int i = 0; i < count; i++) {
            if (i > 0) text.append('\n');
            text.append(entries.get(i).label);
        }
        recent.setText(text);
    }

    private static final class ActivityLine {
        private final String dateTime;
        private final String label;

        private ActivityLine(String dateTime, String label) {
            this.dateTime = dateTime;
            this.label = label;
        }
    }
}
