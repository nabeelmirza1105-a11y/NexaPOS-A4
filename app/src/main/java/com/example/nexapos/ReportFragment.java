package com.example.nexapos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;

/** Work shared by the three reports: load, total and sort. */
public abstract class ReportFragment extends Fragment {
    protected final ArrayList<ReportRow> rows = new ArrayList<>();
    private ArrayAdapter<ReportRow> adapter;

    protected abstract String file();
    protected abstract ReportRow toRow(JSONObject o);
    protected abstract ArrayAdapter<ReportRow> createAdapter();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        View view = inflater.inflate(R.layout.fragment_report, container, false);
        adapter = createAdapter();
        ListView list = view.findViewById(R.id.listReport);
        list.setAdapter(adapter);
        list.setEmptyView(view.findViewById(R.id.tvReportEmpty));
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        ApiClient.get(requireActivity(), file(), body -> {
            if (!isAdded() || getView() == null) return; // another report was opened
            try {
                JSONArray array = new JSONArray(body);
                rows.clear();
                double total = 0;
                for (int i = 0; i < array.length(); i++) {
                    ReportRow row = toRow(array.getJSONObject(i));
                    rows.add(row);
                    total += row.amount;
                }
                adapter.notifyDataSetChanged();
                TextView totalText = getView().findViewById(R.id.tvTotal);
                totalText.setText(AppSettings.money(requireContext(), total));
            } catch (Exception e) {
                Toast.makeText(getContext(), R.string.error_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void sortByName() {
        Collections.sort(rows, (a, b) -> a.name.compareToIgnoreCase(b.name));
        adapter.notifyDataSetChanged();
    }

    public void sortByAmount() { // biggest first
        Collections.sort(rows, (a, b) -> Double.compare(b.amount, a.amount));
        adapter.notifyDataSetChanged();
    }
}
