package com.example.nexapos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;
public final class ProductAdapter extends ArrayAdapter<Product> {
    private final LayoutInflater inflater;

    public ProductAdapter(@NonNull Context context, @NonNull List<Product> products) {
        super(context, 0, products);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.row_product, parent, false);
        }

        Product product = getItem(position);
        if (product == null) return row;

        TextView name = row.findViewById(R.id.tvRowProductName);
        TextView details = row.findViewById(R.id.tvRowProductDetails);
        TextView quantity = row.findViewById(R.id.tvRowProductQuantity);
        name.setText(product.getName());
        String productDetails = getContext().getString(R.string.product_row_details,
                product.getCategory(), MoneyFormatter.format(getContext(), product.getSalePrice()));
        if (product.isTaxable()) {
            productDetails += getContext().getString(R.string.taxable_suffix);
        }
        details.setText(productDetails);
        quantity.setText(getContext().getString(R.string.product_quantity_format,
                product.getQuantity()));
        int color = product.getQuantity() <= AppSettings.lowStock(getContext())
                ? R.color.nexa_danger
                : R.color.nexa_forest;
        quantity.setTextColor(ContextCompat.getColor(getContext(), color));
        return row;
    }
}
