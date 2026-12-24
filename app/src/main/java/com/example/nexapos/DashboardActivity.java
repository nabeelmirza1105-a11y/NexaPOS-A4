package com.example.nexapos;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import androidx.appcompat.app.AppCompatActivity;

/** Required Nexa POS dashboard: five modules in a two-column GridLayout. */
public class DashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        UiInsets.apply(this);
        setSupportActionBar(findViewById(R.id.toolbar));
        String username = getIntent().getStringExtra("username");
        if (state == null && username != null) { // not again after rotation
            Toast.makeText(this, getString(R.string.welcome_user, username),
                    Toast.LENGTH_SHORT).show();
        }
        findViewById(R.id.btnProducts).setOnClickListener(v -> open(ProductsActivity.class));
        findViewById(R.id.btnCustomers).setOnClickListener(v -> open(CustomersActivity.class));
        findViewById(R.id.btnSale).setOnClickListener(v -> open(SaleActivity.class));
        findViewById(R.id.btnPurchase).setOnClickListener(v -> open(PurchaseActivity.class));
        findViewById(R.id.btnReports).setOnClickListener(v -> open(ReportsActivity.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_settings) {
            open(SettingsActivity.class);
        } else if (id == R.id.menu_help) {
            open(HelpActivity.class);
        } else if (id == R.id.menu_location) {
            open(ShopLocationActivity.class);
        } else if (id == R.id.menu_logout) {
            open(LoginActivity.class);
            finish();
        } else if (id == R.id.menu_about) {
            showAbout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void showAbout() {
        String version = "1.0";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) { }
        Toast.makeText(this, getString(R.string.about_text,
                getString(R.string.app_name), version), Toast.LENGTH_SHORT).show();
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(DashboardActivity.this, screen));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Same dashboard, but the two counters now come from the server.
        ApiClient.getQuiet(this, "products.php", body -> showCount(R.id.tvProductCount,
                R.string.dashboard_products_count, body));
        ApiClient.getQuiet(this, "sales.php", body -> showCount(R.id.tvSaleCount,
                R.string.dashboard_sales_count, body));
    }

    private void showCount(int viewId, int formatId, String body) {
        try {
            ((TextView) findViewById(viewId)).setText(getString(formatId, new JSONArray(body).length()));
        } catch (Exception ignored) { }
    }
}
