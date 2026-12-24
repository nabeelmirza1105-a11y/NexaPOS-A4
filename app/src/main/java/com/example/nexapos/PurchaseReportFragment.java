package com.example.nexapos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import org.json.JSONObject;

public class PurchaseReportFragment extends ReportFragment {
    @Override
    protected String file() { return "purchases.php"; }

    @Override
    protected ReportRow toRow(JSONObject o) {
        return new ReportRow("Purchase #" + o.optInt("id"), o.optString("product_name"),
                o.optString("date_time") + "  " + o.optString("payment_status"),
                o.optDouble("total", 0));
    }

    @Override
    protected ArrayAdapter<ReportRow> createAdapter() { return new PurchaseAdapter(); }

    private static class ViewHolder {
        TextView number, name, detail, amount;
    }

    private class PurchaseAdapter extends ArrayAdapter<ReportRow> {
        PurchaseAdapter() { super(requireContext(), R.layout.row_purchase, rows); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) { // create a row only when none can be reused
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.row_purchase, parent, false);
                holder = new ViewHolder();
                holder.number = convertView.findViewById(R.id.tvNumber);
                holder.name = convertView.findViewById(R.id.tvName);
                holder.detail = convertView.findViewById(R.id.tvDetail);
                holder.amount = convertView.findViewById(R.id.tvAmount);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            ReportRow row = getItem(position);
            holder.number.setText(row.number);
            holder.name.setText(row.name);
            holder.detail.setText(row.detail);
            holder.amount.setText(AppSettings.money(requireContext(), row.amount));
            return convertView;
        }
    }
}
