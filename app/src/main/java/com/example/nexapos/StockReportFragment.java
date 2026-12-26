package com.example.nexapos;

import android.content.Context;
import android.widget.ArrayAdapter;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Stock report: every product with its quantity and stock value (quantity x cost). */
public class StockReportFragment extends BaseReportFragment<Product> {

    @Override
    protected String endpoint() {
        return "products.php";
    }

    @Override
    protected ArrayList<Product> parse(String body) throws JSONException {
        return Product.listFromJson(body);
    }

    @Override
    protected ArrayAdapter<Product> createAdapter(Context context, List<Product> list) {
        return new StockReportAdapter(context, list);
    }

    @Override
    protected int totalLabelResource() {
        return R.string.report_stock_total;
    }

    @Override
    protected double amountOf(Product item) {
        return item.getQuantity() * item.getPurchasePrice();
    }

    @Override
    protected String nameOf(Product item) {
        return item.getName();
    }
}
