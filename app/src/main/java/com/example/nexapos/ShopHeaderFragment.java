package com.example.nexapos;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Shop name and today's date; used by the Dashboard and by Reports. */
public class ShopHeaderFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        return inflater.inflate(R.layout.fragment_shop_header, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        String shop = requireContext().getSharedPreferences("nexa_settings", Context.MODE_PRIVATE)
                .getString("shop_name", "Nexa POS");
        ((TextView) requireView().findViewById(R.id.tvShopName)).setText(shop);
        ((TextView) requireView().findViewById(R.id.tvToday)).setText(
                new SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(new Date()));
    }
}
