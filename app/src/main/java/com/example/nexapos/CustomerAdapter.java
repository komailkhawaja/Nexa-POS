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

public final class CustomerAdapter extends ArrayAdapter<Customer> {
    private final LayoutInflater inflater;

    public CustomerAdapter(@NonNull Context context, @NonNull List<Customer> customers) {
        super(context, 0, customers);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.row_customer, parent, false);
        }

        Customer customer = getItem(position);
        if (customer == null) return row;

        TextView name = row.findViewById(R.id.tvRowCustomerName);
        TextView details = row.findViewById(R.id.tvRowCustomerDetails);
        TextView type = row.findViewById(R.id.tvRowCustomerType);
        name.setText(customer.getName());
        String detail = customer.getPhone();
        if (!customer.getAddress().trim().isEmpty()) {
            detail = getContext().getString(R.string.customer_row_contact_format,
                    customer.getPhone(), customer.getAddress());
        }
        details.setText(detail);
        type.setText(customer.getType());
        return row;
    }
}
