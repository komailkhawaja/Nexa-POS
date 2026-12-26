package com.example.nexapos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Shop name and today's date; used by the Dashboard and Reports layouts. */
public class ShopHeaderFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shop_header, container, false);
    }

    @Override
    public void onResume() {
        super.onResume(); // runs again after returning from Settings
        View view = requireView();
        ((TextView) view.findViewById(R.id.tvShopName)).setText(AppSettings.shopName(requireContext()));
        ((TextView) view.findViewById(R.id.tvShopDate)).setText(
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date()));
    }
}
