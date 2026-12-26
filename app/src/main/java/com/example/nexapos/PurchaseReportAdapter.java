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

/** Row adapter of the Purchase report (row_report_purchase.xml). */
public final class PurchaseReportAdapter extends ArrayAdapter<PurchaseRecord> {

    private static final class ViewHolder {
        TextView product;
        TextView reference;
        TextView date;
        TextView amount;
    }

    private final LayoutInflater inflater;

    public PurchaseReportAdapter(@NonNull Context context,
                                 @NonNull List<PurchaseRecord> purchases) {
        super(context, 0, purchases);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.row_report_purchase, parent, false);
            holder = new ViewHolder();
            holder.product = convertView.findViewById(R.id.tvPurchaseProduct);
            holder.reference = convertView.findViewById(R.id.tvPurchaseRef);
            holder.date = convertView.findViewById(R.id.tvPurchaseDate);
            holder.amount = convertView.findViewById(R.id.tvPurchaseAmount);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        PurchaseRecord purchase = getItem(position);
        if (purchase == null) return convertView;

        holder.product.setText(getContext().getString(R.string.sale_quantity_x_product,
                purchase.getQuantity(), purchase.getProductName()));
        holder.reference.setText(getContext().getString(R.string.purchase_ref_format,
                purchase.getId(), purchase.getPaymentStatus()));
        holder.date.setText(purchase.getDateTime());
        holder.amount.setText(MoneyFormatter.format(getContext(), purchase.getTotal()));
        return convertView;
    }
}
