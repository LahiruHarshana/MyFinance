package com.example.myfinance.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myfinance.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for adding new transactions (income or expense).
 * User fills in the form and we send the data back to MainActivity.
 * 
 * PRO UPGRADE: Now also handles editing existing transactions.
 * If launched with EXTRA_EXPENSE_ID, acts as "Update" mode instead of "Add"
 * mode.
 */
public class AddExpenseActivity extends AppCompatActivity {

    // Keys for passing data back via Intent
    public static final String EXTRA_AMOUNT = "com.example.myfinance.EXTRA_AMOUNT";
    public static final String EXTRA_CATEGORY = "com.example.myfinance.EXTRA_CATEGORY";
    public static final String EXTRA_NOTE = "com.example.myfinance.EXTRA_NOTE";
    public static final String EXTRA_TYPE = "com.example.myfinance.EXTRA_TYPE";

    // PRO FEATURE: Extra keys for editing
    public static final String EXTRA_EXPENSE_ID = "com.example.myfinance.EXTRA_EXPENSE_ID";
    public static final String EXTRA_DATE = "com.example.myfinance.EXTRA_DATE";

    private EditText editAmount;
    private Spinner spinnerCategory;
    private EditText editNote;
    private RadioGroup radioType;
    private Button btnSave;

    // PRO FIX: Header TextView for Add/Edit title
    private TextView txtHeader;

    // Separate category lists for income and expense
    private List<String> expenseCategories;
    private List<String> incomeCategories;

    // PRO FEATURE: Edit mode variables
    private boolean isEditMode = false;
    private int editExpenseId = -1;
    private long editDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // Get references to views
        editAmount = findViewById(R.id.edit_text_amount);
        spinnerCategory = findViewById(R.id.spinner_category);
        editNote = findViewById(R.id.edit_text_note);
        radioType = findViewById(R.id.radio_group_type);
        btnSave = findViewById(R.id.button_save);
        txtHeader = findViewById(R.id.text_view_header);

        // Set up category lists
        setupCategories();

        // Start with expense categories showing (expense is default selected)
        updateCategorySpinner(false);

        // Change categories when user switches between income/expense
        radioType.setOnCheckedChangeListener((group, checkedId) -> {
            boolean isIncome = (checkedId == R.id.radio_income);
            updateCategorySpinner(isIncome);
        });

        // PRO FEATURE: Check if we're in edit mode
        checkEditMode();

        // Save button click
        btnSave.setOnClickListener(v -> saveTransaction());

        // Add title and back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_menu_close_clear_cancel);
            if (isEditMode) {
                setTitle("Edit Transaction");
            } else {
                setTitle("Add Transaction");
            }
        }
    }

    /**
     * PRO FEATURE: Check if we received an expense to edit.
     * If yes, pre-fill the form with existing data.
     */
    private void checkEditMode() {
        Intent intent = getIntent();

        // Check if we have an expense ID (means edit mode)
        if (intent.hasExtra(EXTRA_EXPENSE_ID)) {
            isEditMode = true;
            editExpenseId = intent.getIntExtra(EXTRA_EXPENSE_ID, -1);
            editDate = intent.getLongExtra(EXTRA_DATE, System.currentTimeMillis());

            // Get existing values
            double amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0.0);
            String category = intent.getStringExtra(EXTRA_CATEGORY);
            String note = intent.getStringExtra(EXTRA_NOTE);
            String type = intent.getStringExtra(EXTRA_TYPE);

            // Pre-fill amount
            editAmount.setText(String.valueOf(amount));

            // Pre-fill note
            if (note != null) {
                editNote.setText(note);
            }

            // Set the transaction type radio button
            if ("INCOME".equals(type)) {
                radioType.check(R.id.radio_income);
                updateCategorySpinner(true);
                // Find and select the category in income list
                selectCategoryInSpinner(category, incomeCategories);
            } else {
                radioType.check(R.id.radio_expense);
                updateCategorySpinner(false);
                // Find and select the category in expense list
                selectCategoryInSpinner(category, expenseCategories);
            }

            // Change button text to indicate update
            btnSave.setText("Update Transaction");

            // PRO FIX: Update header text for edit mode
            txtHeader.setText("Edit Transaction");
        }
    }

    /**
     * PRO FEATURE: Select a category in the spinner.
     * Used to pre-select the category when editing.
     */
    private void selectCategoryInSpinner(String category, List<String> categories) {
        if (category == null)
            return;

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equals(category)) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    /**
     * Create the category lists.
     * I'm using ArrayLists so they can be passed to the adapter easily.
     */
    private void setupCategories() {
        // Expense categories
        expenseCategories = new ArrayList<>();
        expenseCategories.add("Food");
        expenseCategories.add("Transport");
        expenseCategories.add("Bills");
        expenseCategories.add("Entertainment");
        expenseCategories.add("Shopping");
        expenseCategories.add("Health");
        expenseCategories.add("Other");

        // Income categories
        incomeCategories = new ArrayList<>();
        incomeCategories.add("Salary");
        incomeCategories.add("Freelance");
        incomeCategories.add("Investment");
        incomeCategories.add("Gift");
        incomeCategories.add("Refund");
        incomeCategories.add("Other");
    }

    /**
     * Update the spinner to show the right categories based on transaction type.
     */
    private void updateCategorySpinner(boolean isIncome) {
        List<String> categories;
        if (isIncome) {
            categories = incomeCategories;
        } else {
            categories = expenseCategories;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    /**
     * Validate input and save the transaction.
     */
    private void saveTransaction() {
        String amountStr = editAmount.getText().toString().trim();
        String note = editNote.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Check if amount is empty
        if (TextUtils.isEmpty(amountStr)) {
            editAmount.setError("Please enter amount");
            editAmount.requestFocus();
            return;
        }

        // Try to parse the amount
        double amount;
        try {
            amount = Double.parseDouble(amountStr);

            // Make sure it's positive
            if (amount <= 0) {
                editAmount.setError("Amount must be greater than 0");
                editAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            editAmount.setError("Invalid amount");
            editAmount.requestFocus();
            return;
        }

        // Figure out which type is selected
        int selectedId = radioType.getCheckedRadioButtonId();
        String type;
        if (selectedId == R.id.radio_income) {
            type = "INCOME";
        } else {
            type = "EXPENSE";
        }

        // Send data back to MainActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_AMOUNT, amount);
        resultIntent.putExtra(EXTRA_CATEGORY, category);
        resultIntent.putExtra(EXTRA_NOTE, note);
        resultIntent.putExtra(EXTRA_TYPE, type);

        // PRO FEATURE: Include ID and date if editing
        if (isEditMode) {
            resultIntent.putExtra(EXTRA_EXPENSE_ID, editExpenseId);
            resultIntent.putExtra(EXTRA_DATE, editDate);
        }

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
