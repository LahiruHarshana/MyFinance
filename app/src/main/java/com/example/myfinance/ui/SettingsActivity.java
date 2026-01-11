package com.example.myfinance.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfinance.R;
import com.example.myfinance.viewmodel.ExpenseViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SettingsActivity extends AppCompatActivity {

    private ExpenseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationHelper.setupBottomNavigation(this, bottomNav, R.id.nav_settings);

        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        setupActionButtons();
    }

    private void setupActionButtons() {
        Button btnExport = findViewById(R.id.button_export_data);
        Button btnClear = findViewById(R.id.button_clear_data);

        btnExport.setOnClickListener(v -> {
            Toast.makeText(this, "📤 Exported to CSV (Demo)", Toast.LENGTH_LONG).show();
        });

        btnClear.setOnClickListener(v -> {
            showClearDataDialog();
        });
    }

    private void showClearDataDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Data")
                .setMessage("Are you sure you want to delete all transactions? This action cannot be undone.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes, Delete All", (dialog, which) -> {
                    viewModel.deleteAllExpenses();
                    Toast.makeText(this, "🗑️ All data cleared successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
