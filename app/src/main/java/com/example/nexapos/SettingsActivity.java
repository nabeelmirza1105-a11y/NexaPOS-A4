package com.example.nexapos;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private EditText etShop, etLow, etDiscount;
    private Spinner spCurrency;
    private RadioGroup rgReceipt;
    private CheckBox cbTax;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        UiInsets.apply(this);
        etShop = findViewById(R.id.etShop);
        etLow = findViewById(R.id.etLow);
        etDiscount = findViewById(R.id.etDiscount);
        spCurrency = findViewById(R.id.spCurrency);
        rgReceipt = findViewById(R.id.rgReceipt);
        cbTax = findViewById(R.id.cbTax);

        if (state == null) load(); // after rotation the typed values are kept

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    /** Shows the saved values, or the defaults. */
    private void load() {
        SharedPreferences p = AppSettings.prefs(this);
        etShop.setText(p.getString("shop_name", "Nexa POS"));
        spCurrency.setSelection("$".equals(p.getString("currency", "Rs")) ? 1 : 0);
        etLow.setText(String.valueOf(AppSettings.lowStock(this)));
        etDiscount.setText(String.valueOf(AppSettings.discount(this)));
        String style = p.getString("receipt", "Print");
        rgReceipt.check(style.equals("Share") ? R.id.rbShare
                : style.equals("None") ? R.id.rbNone : R.id.rbPrint);
        cbTax.setChecked(p.getBoolean("show_tax", false));
    }

    /** Validates first, then saves. */
    private void save() {
        String shop = etShop.getText().toString().trim();
        int low = number(etLow);
        int discount = number(etDiscount);
        boolean valid = true;

        if (shop.isEmpty()) {
            etShop.setError(getString(R.string.err_shop));
            valid = false;
        }
        if (low < 1) {
            etLow.setError(getString(R.string.err_low));
            valid = false;
        }
        if (discount < 0 || discount > 100) {
            etDiscount.setError(getString(R.string.err_discount));
            valid = false;
        }
        if (!valid) return;

        int checked = rgReceipt.getCheckedRadioButtonId();
        String style = checked == R.id.rbShare ? "Share"
                : checked == R.id.rbNone ? "None" : "Print";
        AppSettings.prefs(this).edit()
                .putString("shop_name", shop)
                .putString("currency", spCurrency.getSelectedItem().toString())
                .putInt("low_stock", low)
                .putInt("discount", discount)
                .putString("receipt", style)
                .putBoolean("show_tax", cbTax.isChecked())
                .apply();
        Toast.makeText(this, R.string.set_saved, Toast.LENGTH_SHORT).show();
    }

    /** Returns -1 when the box is empty or not a number. */
    private int number(EditText box) {
        try {
            return Integer.parseInt(box.getText().toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
