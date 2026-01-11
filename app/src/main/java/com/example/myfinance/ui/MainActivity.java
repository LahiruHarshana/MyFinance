package com.example.myfinance.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import com.example.myfinance.R;
import com.example.myfinance.data.CategoryTotal;
import com.example.myfinance.data.Expense;
import com.example.myfinance.viewmodel.ExpenseViewModel;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final int ADD_EXPENSE_REQUEST = 1;
    public static final int EDIT_EXPENSE_REQUEST = 2;

    private ExpenseViewModel viewModel;
    private TextView txtBalance;
    private TextView txtIncome;
    private TextView txtExpense;

    private TextView txtGreeting;
    private TextView txtDate;

    private PieChart pieChart;
    private CardView chartCard;

    private Spinner spinnerFilter;

    private RecyclerView recyclerView;
    private LinearLayout emptyStateLayout;

    private double currentIncome = 0.0;
    private double currentExpense = 0.0;

    private int[] chartColors = {
            Color.parseColor("#8B5CF6"), // Purple
            Color.parseColor("#06B6D4"), // Cyan
            Color.parseColor("#F59E0B"), // Amber
            Color.parseColor("#10B981"), // Emerald
            Color.parseColor("#EC4899"), // Pink
            Color.parseColor("#3B82F6"), // Blue
            Color.parseColor("#EF4444") // Red
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        txtBalance = findViewById(R.id.text_view_balance);
        txtIncome = findViewById(R.id.text_view_total_income);
        txtExpense = findViewById(R.id.text_view_total_expense);
        txtGreeting = findViewById(R.id.text_view_greeting);
        txtDate = findViewById(R.id.text_view_date);
        recyclerView = findViewById(R.id.recycler_view);
        emptyStateLayout = findViewById(R.id.layout_empty_state);
        pieChart = findViewById(R.id.pie_chart);
        chartCard = findViewById(R.id.card_view_chart);
        spinnerFilter = findViewById(R.id.spinner_filter);

        setupGreetingHeader();

        FloatingActionButton fabAdd = findViewById(R.id.button_add_expense);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            startActivityForResult(intent, ADD_EXPENSE_REQUEST);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        ExpenseAdapter adapter = new ExpenseAdapter();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        setupFilterSpinner();

        setupPieChart();

        viewModel.getAllExpenses().observe(this, expenses -> {
            adapter.setExpenses(expenses);

            updateEmptyState(expenses);
        });

        viewModel.getTotalIncome().observe(this, income -> {
            if (income != null) {
                currentIncome = income;
            } else {
                currentIncome = 0.0;
            }
            txtIncome.setText(String.format(Locale.getDefault(), "$%.2f", currentIncome));
            updateBalance();
        });

        viewModel.getTotalExpense().observe(this, expense -> {
            if (expense != null) {
                currentExpense = expense;
            } else {
                currentExpense = 0.0;
            }
            txtExpense.setText(String.format(Locale.getDefault(), "$%.2f", currentExpense));
            updateBalance();
        });

        viewModel.getCategoryTotals().observe(this, categoryTotals -> {
            updatePieChart(categoryTotals);
        });

        adapter.setOnDeleteClickListener(expense -> {
            viewModel.delete(expense);

            String msg;
            if (expense.isIncome()) {
                msg = "Income deleted";
            } else {
                msg = "Expense deleted";
            }
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        adapter.setOnItemClickListener(expense -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            intent.putExtra(AddExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
            intent.putExtra(AddExpenseActivity.EXTRA_AMOUNT, expense.getAmount());
            intent.putExtra(AddExpenseActivity.EXTRA_CATEGORY, expense.getCategory());
            intent.putExtra(AddExpenseActivity.EXTRA_NOTE, expense.getNote());
            intent.putExtra(AddExpenseActivity.EXTRA_TYPE, expense.getType());
            intent.putExtra(AddExpenseActivity.EXTRA_DATE, expense.getDate());
            startActivityForResult(intent, EDIT_EXPENSE_REQUEST);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationHelper.setupBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setQueryHint("Search transactions...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    viewModel.clearSearch();
                } else {
                    viewModel.setSearchQuery(newText);
                }
                return true;
            }
        });

        searchView.setOnCloseListener(() -> {
            viewModel.clearSearch();
            return false;
        });

        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private void setupGreetingHeader() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        String greeting;
        if (hour >= 5 && hour < 12) {
            greeting = "Good Morning ☀️";
        } else if (hour >= 12 && hour < 17) {
            greeting = "Good Afternoon 👋";
        } else if (hour >= 17 && hour < 21) {
            greeting = "Good Evening 🌅";
        } else {
            greeting = "Good Night 🌙";
        }
        txtGreeting.setText(greeting);

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        String dateStr = dateFormat.format(new Date());
        txtDate.setText(dateStr);
    }

    private void setupFilterSpinner() {
        String[] filterOptions = { "All Time", "This Month" };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filterOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    viewModel.setFilterAllTime();
                } else {
                    viewModel.setFilterThisMonth();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);

        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.parseColor("#21262D"));
        pieChart.setTransparentCircleColor(Color.parseColor("#21262D"));
        pieChart.setTransparentCircleAlpha(110);
        pieChart.setHoleRadius(50f);
        pieChart.setTransparentCircleRadius(55f);

        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Expenses");
        pieChart.setCenterTextSize(14f);
        pieChart.setCenterTextColor(Color.parseColor("#F0F6FC"));

        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setXEntrySpace(7f);
        legend.setYEntrySpace(0f);
        legend.setYOffset(0f);
        legend.setTextColor(Color.parseColor("#8B949E"));

        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setEntryLabelTextSize(10f);
    }

    private void updatePieChart(List<CategoryTotal> categoryTotals) {
        if (categoryTotals == null || categoryTotals.isEmpty()) {
            chartCard.setVisibility(View.GONE);
            return;
        }

        chartCard.setVisibility(View.VISIBLE);

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (CategoryTotal categoryTotal : categoryTotals) {
            entries.add(new PieEntry((float) categoryTotal.getTotal(), categoryTotal.getCategory()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        ArrayList<Integer> colors = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            colors.add(chartColors[i % chartColors.length]);
        }
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.WHITE);
        pieChart.setData(data);

        pieChart.invalidate();
        pieChart.animateY(1000);
    }

    private void updateEmptyState(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }

    private void updateBalance() {
        double balance = currentIncome - currentExpense;
        txtBalance.setText(String.format(Locale.getDefault(), "$%.2f", balance));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {

            double amount = data.getDoubleExtra(AddExpenseActivity.EXTRA_AMOUNT, 0.0);
            String category = data.getStringExtra(AddExpenseActivity.EXTRA_CATEGORY);
            String note = data.getStringExtra(AddExpenseActivity.EXTRA_NOTE);
            String type = data.getStringExtra(AddExpenseActivity.EXTRA_TYPE);

            if (requestCode == ADD_EXPENSE_REQUEST) {
                long date = System.currentTimeMillis();
                Expense newExpense = new Expense(amount, category, date, note, type);
                viewModel.insert(newExpense);

                String msg;
                if ("INCOME".equals(type)) {
                    msg = "Income saved";
                } else {
                    msg = "Expense saved";
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();

            } else if (requestCode == EDIT_EXPENSE_REQUEST) {
                int id = data.getIntExtra(AddExpenseActivity.EXTRA_EXPENSE_ID, -1);
                long date = data.getLongExtra(AddExpenseActivity.EXTRA_DATE, System.currentTimeMillis());

                if (id != -1) {
                    Expense updatedExpense = new Expense(amount, category, date, note, type);
                    updatedExpense.setId(id);
                    viewModel.update(updatedExpense);

                    Toast.makeText(this, "Transaction updated", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
