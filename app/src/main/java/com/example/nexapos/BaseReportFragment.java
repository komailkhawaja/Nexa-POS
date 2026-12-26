package com.example.nexapos;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Common work of the three report fragments: load the list from the API in onResume(),
 * show it in a ListView, calculate the total in Java and sort on request.
 * Each subclass supplies its own endpoint, parsing, adapter and row layout.
 */
public abstract class BaseReportFragment<T> extends Fragment {

    private static final int SORT_NONE = 0;
    private static final int SORT_NAME = 1;
    private static final int SORT_AMOUNT = 2;

    private final ArrayList<T> items = new ArrayList<>();
    private ArrayAdapter<T> adapter;
    private ApiClient api;
    private ListView listView;
    private TextView emptyView;
    private TextView totalLabel;
    private TextView totalAmount;
    private int sortMode = SORT_NONE;

    /** PHP file to call, for example "sales.php". */
    protected abstract String endpoint();

    /** Turns the JSON text into a list of records. */
    protected abstract ArrayList<T> parse(String body) throws JSONException;

    /** Each fragment returns its own custom adapter (with its own row layout). */
    protected abstract ArrayAdapter<T> createAdapter(Context context, List<T> list);

    /** Text for the label next to the total, for example "Total sales". */
    protected abstract int totalLabelResource();

    /** The amount of one record (used for the total and for Sort by Amount). */
    protected abstract double amountOf(T item);

    /** The name of one record (used for Sort by Name). */
    protected abstract String nameOf(T item);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        listView = view.findViewById(R.id.lvReportRows);
        emptyView = view.findViewById(R.id.tvEmptyReports);
        totalLabel = view.findViewById(R.id.tvReportTotalLabel);
        totalAmount = view.findViewById(R.id.tvReportTotal);

        api = new ApiClient(requireContext());
        adapter = createAdapter(requireContext(), items);
        listView.setAdapter(adapter);
        totalLabel.setText(totalLabelResource());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReport();
    }

    private void loadReport() {
        api.get(endpoint(), new ApiClient.Callback() {
            @Override
            public void onResponse(String body) {
                // The reply can arrive after the user has left this fragment.
                if (!isAdded() || getView() == null) return;
                try {
                    ArrayList<T> loaded = parse(body);
                    items.clear();
                    items.addAll(loaded);
                    applySort();
                    showTotal();
                } catch (JSONException exception) {
                    api.showBadResponse();
                }
            }
        });
    }

    // ---- Public methods called by ReportsActivity (Sort popup menu) ----

    public void sortByName() {
        sortMode = SORT_NAME;
        applySort();
    }

    public void sortByAmount() {
        sortMode = SORT_AMOUNT;
        applySort();
    }

    // ---- Internal helpers ----

    private void applySort() {
        if (sortMode == SORT_NAME) {
            // A to Z, ignoring upper/lower case
            Collections.sort(items, (a, b) -> nameOf(a).compareToIgnoreCase(nameOf(b)));
        } else if (sortMode == SORT_AMOUNT) {
            // biggest amount first
            Collections.sort(items, (a, b) -> Double.compare(amountOf(b), amountOf(a)));
        }
        adapter.notifyDataSetChanged();
        boolean empty = items.isEmpty();
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // The total is calculated here in Java, not by the server.
    private void showTotal() {
        double total = 0;
        for (T item : items) {
            total += amountOf(item);
        }
        totalAmount.setText(MoneyFormatter.format(requireContext(), total));
    }
}
