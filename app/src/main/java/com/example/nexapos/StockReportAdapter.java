package com.example.nexapos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** Row adapter of the Stock report (row_report_stock.xml). */
public final class StockReportAdapter extends ArrayAdapter<Product> {

    private static final class ViewHolder {
        TextView name;
        TextView details;
        TextView quantity;
        TextView value;
    }

    private final LayoutInflater inflater;

    public StockReportAdapter(@NonNull Context context, @NonNull List<Product> products) {
        super(context, 0, products);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.row_report_stock, parent, false);
            holder = new ViewHolder();
            holder.name = convertView.findViewById(R.id.tvStockName);
            holder.details = convertView.findViewById(R.id.tvStockDetails);
            holder.quantity = convertView.findViewById(R.id.tvStockQuantity);
            holder.value = convertView.findViewById(R.id.tvStockValue);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Product product = getItem(position);
        if (product == null) return convertView;

        holder.name.setText(product.getName());
        holder.details.setText(getContext().getString(R.string.stock_row_details,
                product.getCategory(),
                MoneyFormatter.format(getContext(), product.getPurchasePrice())));
        holder.quantity.setText(getContext().getString(R.string.product_quantity_format,
                product.getQuantity()));
        holder.value.setText(MoneyFormatter.format(getContext(),
                product.getQuantity() * product.getPurchasePrice()));
        return convertView;
    }
}
