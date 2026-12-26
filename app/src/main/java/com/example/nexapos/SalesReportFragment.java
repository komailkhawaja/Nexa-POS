package com.example.nexapos;

import android.content.Context;
import android.widget.ArrayAdapter;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Sales report: invoice number, party (customer) name, date and amount. */
public class SalesReportFragment extends BaseReportFragment<SaleRecord> {

    @Override
    protected String endpoint() {
        return "sales.php";
    }

    @Override
    protected ArrayList<SaleRecord> parse(String body) throws JSONException {
        return SaleRecord.listFromJson(body);
    }

    @Override
    protected ArrayAdapter<SaleRecord> createAdapter(Context context, List<SaleRecord> list) {
        return new SaleReportAdapter(context, list);
    }

    @Override
    protected int totalLabelResource() {
        return R.string.report_sales_total;
    }

    @Override
    protected double amountOf(SaleRecord item) {
        return item.getTotal();
    }

    @Override
    protected String nameOf(SaleRecord item) {
        String name = item.getCustomerName();
        return name == null || name.isEmpty() ? getString(R.string.customer_walk_in) : name;
    }
}
