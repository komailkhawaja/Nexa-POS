package com.example.nexapos;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;

/**
 * Reports screen. The three buttons swap SalesReportFragment, PurchaseReportFragment
 * and StockReportFragment into one container with a FragmentTransaction.
 */
public class ReportsActivity extends AppCompatActivity {

    private static final String KEY_REPORT = "current_report";
    private static final int REPORT_SALES = 0;
    private static final int REPORT_PURCHASE = 1;
    private static final int REPORT_STOCK = 2;

    private int currentReport = REPORT_SALES;
    private Button[] tabButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        tabButtons = new Button[]{
                findViewById(R.id.btnReportSales),
                findViewById(R.id.btnReportPurchase),
                findViewById(R.id.btnReportStock)
        };
        tabButtons[REPORT_SALES].setOnClickListener(v -> showReport(REPORT_SALES));
        tabButtons[REPORT_PURCHASE].setOnClickListener(v -> showReport(REPORT_PURCHASE));
        tabButtons[REPORT_STOCK].setOnClickListener(v -> showReport(REPORT_STOCK));
        findViewById(R.id.btnSortReport).setOnClickListener(v -> showSortMenu(v));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        if (savedInstanceState != null) {
            // After a rotation: remember which report was open.
            currentReport = savedInstanceState.getInt(KEY_REPORT, REPORT_SALES);
        }
        if (getSupportFragmentManager().findFragmentById(R.id.reportContainer) == null) {
            showReport(currentReport); // Sales first on a fresh start
        } else {
            highlightTab(currentReport); // Android already restored the fragment itself
        }
    }

    // Called before the screen is rotated: save the open report.
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_REPORT, currentReport);
    }

    private void showReport(int report) {
        Fragment fragment;
        if (report == REPORT_PURCHASE) {
            fragment = new PurchaseReportFragment();
        } else if (report == REPORT_STOCK) {
            fragment = new StockReportFragment();
        } else {
            fragment = new SalesReportFragment();
        }
        // No addToBackStack(): Back from Reports returns to the Dashboard.
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.reportContainer, fragment)
                .commit();
        currentReport = report;
        highlightTab(report);
    }

    // The selected button is dark green, the others light green.
    private void highlightTab(int selected) {
        for (int i = 0; i < tabButtons.length; i++) {
            boolean isSelected = i == selected;
            tabButtons[i].setBackgroundTintList(ColorStateList.valueOf(getColor(
                    isSelected ? R.color.nexa_forest : R.color.nexa_surface_green)));
            tabButtons[i].setTextColor(getColor(
                    isSelected ? R.color.nexa_white : R.color.nexa_forest));
        }
    }

    private void showSortMenu(android.view.View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_report_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            // Ask the fragment that is on screen right now.
            Fragment visible = getSupportFragmentManager()
                    .findFragmentById(R.id.reportContainer);
            if (!(visible instanceof BaseReportFragment)) return true;
            BaseReportFragment<?> report = (BaseReportFragment<?>) visible;
            if (item.getItemId() == R.id.sort_by_name) {
                report.sortByName();
            } else if (item.getItemId() == R.id.sort_by_amount) {
                report.sortByAmount();
            }
            return true;
        });
        popup.show();
    }
}
