package com.example.nexapos;

import android.content.Context;
import android.widget.ArrayAdapter;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Purchase report: reference number, product, date, payment status and amount. */
public class PurchaseReportFragment extends BaseReportFragment<PurchaseRecord> {

    @Override
    protected String endpoint() {
        return "purchases.php";
    }

    @Override
    protected ArrayList<PurchaseRecord> parse(String body) throws JSONException {
        return PurchaseRecord.listFromJson(body);
    }

    @Override
    protected ArrayAdapter<PurchaseRecord> createAdapter(Context context,
                                                         List<PurchaseRecord> list) {
        return new PurchaseReportAdapter(context, list);
    }

    @Override
    protected int totalLabelResource() {
        return R.string.report_purchases_total;
    }

    @Override
    protected double amountOf(PurchaseRecord item) {
        return item.getTotal();
    }

    @Override
    protected String nameOf(PurchaseRecord item) {
        return item.getProductName();
    }
}
