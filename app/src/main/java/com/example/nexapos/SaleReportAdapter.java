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

/** Row adapter of the Sales report (row_report_sale.xml). */
public final class SaleReportAdapter extends ArrayAdapter<SaleRecord> {

    // Keeps the four TextViews of a row so findViewById() runs only once per row.
    private static final class ViewHolder {
        TextView party;
        TextView invoice;
        TextView date;
        TextView amount;
    }

    private final LayoutInflater inflater;

    public SaleReportAdapter(@NonNull Context context, @NonNull List<SaleRecord> sales) {
        super(context, 0, sales);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            // Only a brand-new row is inflated; scrolled-off rows are reused.
            convertView = inflater.inflate(R.layout.row_report_sale, parent, false);
            holder = new ViewHolder();
            holder.party = convertView.findViewById(R.id.tvSaleParty);
            holder.invoice = convertView.findViewById(R.id.tvSaleInvoice);
            holder.date = convertView.findViewById(R.id.tvSaleDate);
            holder.amount = convertView.findViewById(R.id.tvSaleAmount);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        SaleRecord sale = getItem(position);
        if (sale == null) return convertView;

        String party = sale.getCustomerName();
        holder.party.setText(party == null || party.isEmpty()
                ? getContext().getString(R.string.customer_walk_in) : party);
        holder.invoice.setText(getContext().getString(R.string.invoice_format, sale.getId()));
        holder.date.setText(sale.getDateTime());
        holder.amount.setText(MoneyFormatter.format(getContext(), sale.getTotal()));
        return convertView;
    }
}
