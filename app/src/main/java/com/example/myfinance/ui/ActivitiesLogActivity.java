package com.example.myfinance.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfinance.R;
import com.example.myfinance.viewmodel.ExpenseViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ActivitiesLogActivity extends AppCompatActivity {

    private ExpenseViewModel viewModel;
    private ExpenseAdapter adapter;

    private TextView txtFromDate;
    private TextView txtToDate;
    private Spinner spinnerCategory;
    private Button btnApplyFilter;

    private long fromDateTimestamp;
    private long toDateTimestamp;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
    private Calendar fromCalendar = Calendar.getInstance();
    private Calendar toCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_activities_log);

        Toolbar toolbar = findViewById(R.id.toolbar_activities);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Activities Log");
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationHelper.setupBottomNavigation(this, bottomNav, R.id.nav_activities);

        txtFromDate = findViewById(R.id.text_from_date);
        txtToDate = findViewById(R.id.text_to_date);
        spinnerCategory = findViewById(R.id.spinner_category_filter);
        btnApplyFilter = findViewById(R.id.button_apply_filter);
        RecyclerView recyclerView = findViewById(R.id.recycler_view_filtered);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        adapter = new ExpenseAdapter();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        toCalendar = Calendar.getInstance();
        fromCalendar = Calendar.getInstance();
        fromCalendar.add(Calendar.DAY_OF_MONTH, -30);

        updateDateDisplays();

        setupCategorySpinner();

        txtFromDate.setOnClickListener(v -> showFromDatePicker());
        txtToDate.setOnClickListener(v -> showToDatePicker());

        btnApplyFilter.setOnClickListener(v -> applyFilter());

        applyFilter();
    }

    private void setupCategorySpinner() {
        List<String> categories = new ArrayList<>();
        categories.add("All");
        categories.add("Food");
        categories.add("Transport");
        categories.add("Bills");
        categories.add("Entertainment");
        categories.add("Shopping");
        categories.add("Health");
        categories.add("Other");
        categories.add("Salary");
        categories.add("Freelance");
        categories.add("Investment");
        categories.add("Gift");
        categories.add("Refund");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);
    }

    private void updateDateDisplays() {
        txtFromDate.setText(dateFormat.format(fromCalendar.getTime()));
        txtToDate.setText(dateFormat.format(toCalendar.getTime()));

        fromDateTimestamp = getStartOfDay(fromCalendar);
        toDateTimestamp = getEndOfDay(toCalendar);
    }

    private long getStartOfDay(Calendar cal) {
        Calendar start = (Calendar) cal.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start.getTimeInMillis();
    }

    private long getEndOfDay(Calendar cal) {
        Calendar end = (Calendar) cal.clone();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);
        return end.getTimeInMillis();
    }

    private void showFromDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    fromCalendar.set(year, month, dayOfMonth);
                    updateDateDisplays();
                },
                fromCalendar.get(Calendar.YEAR),
                fromCalendar.get(Calendar.MONTH),
                fromCalendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showToDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    toCalendar.set(year, month, dayOfMonth);
                    updateDateDisplays();
                },
                toCalendar.get(Calendar.YEAR),
                toCalendar.get(Calendar.MONTH),
                toCalendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void applyFilter() {
        String category = spinnerCategory.getSelectedItem().toString();

        viewModel.getFilteredExpenses(fromDateTimestamp, toDateTimestamp, category)
                .observe(this, expenses -> {
                    adapter.setExpenses(expenses);

                    if (expenses == null || expenses.isEmpty()) {
                        Toast.makeText(this, "No transactions found for this filter", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Found " + expenses.size() + " transactions", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
