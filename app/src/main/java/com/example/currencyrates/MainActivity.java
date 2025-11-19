package com.example.currencyrates;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String URL_FLOATRATES = "https://www.floatrates.com/daily/usd.xml";

    private EditText edtFilter;
    private ListView listViewRates;

    private ArrayAdapter<String> adapter;
    private List<CurrencyRate> allRates = new ArrayList<>();
    private List<String> displayList = new ArrayList<>();  // strings for ListView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtFilter = findViewById(R.id.edtFilter);
        listViewRates = findViewById(R.id.listViewRates);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listViewRates.setAdapter(adapter);

        setupFilter();
        loadData();
    }

    private void setupFilter() {
        edtFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // not used
            }
        });
    }

    private void filterList(String query) {
        displayList.clear();
        if (query == null) {
            query = "";
        }
        String lowerQuery = query.toLowerCase();

        for (CurrencyRate rate : allRates) {
            String code = rate.getCode().toLowerCase();
            String name = rate.getName() != null ? rate.getName().toLowerCase() : "";

            if (code.contains(lowerQuery) || name.contains(lowerQuery)) {
                displayList.add(rate.toDisplayString());
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void loadData() {
        Toast.makeText(this, "Loading currency rates...", Toast.LENGTH_SHORT).show();

        DataLoader loader = new DataLoader(new DataLoader.DataLoadedListener() {
            @Override
            public void onDataLoaded(List<CurrencyRate> rates) {
                allRates.clear();
                allRates.addAll(rates);

                displayList.clear();
                for (CurrencyRate rate : allRates) {
                    displayList.add(rate.toDisplayString());
                }
                adapter.notifyDataSetChanged();

                Toast.makeText(MainActivity.this, "Loaded " + allRates.size() + " currencies", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                String message = (e != null) ? e.getMessage() : "Unknown error";
                Toast.makeText(MainActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
            }
        });

        loader.execute(URL_FLOATRATES);
    }
}
