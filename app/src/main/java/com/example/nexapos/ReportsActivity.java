package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class ReportsActivity extends AppCompatActivity {
    private int selected = 0; // 0 sales, 1 purchase, 2 stock

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_reports);
        UiInsets.apply(this);

        if (state == null) {
            show(0); // Sales first
        } else {
            selected = state.getInt("report"); // Android restores the fragment itself
        }

        findViewById(R.id.btnSales).setOnClickListener(v -> show(0));
        findViewById(R.id.btnPurchases).setOnClickListener(v -> show(1));
        findViewById(R.id.btnStock).setOnClickListener(v -> show(2));
        findViewById(R.id.btnSort).setOnClickListener(this::showSortMenu);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    /** Replaces the report in the container. No addToBackStack, so Back leaves Reports. */
    private void show(int report) {
        selected = report;
        Fragment fragment = report == 1 ? new PurchaseReportFragment()
                : report == 2 ? new StockReportFragment() : new SalesReportFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.reportContainer, fragment).commit();
    }

    private void showSortMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.reportContainer);
            if (current instanceof ReportFragment) {
                if (item.getItemId() == R.id.sort_name) {
                    ((ReportFragment) current).sortByName();
                } else {
                    ((ReportFragment) current).sortByAmount();
                }
            }
            return true;
        });
        popup.show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("report", selected);
    }
}
