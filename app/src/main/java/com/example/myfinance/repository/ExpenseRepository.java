package com.example.myfinance.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.myfinance.data.AppDatabase;
import com.example.myfinance.data.CategoryTotal;
import com.example.myfinance.data.Expense;
import com.example.myfinance.data.ExpenseDao;

import java.util.List;

public class ExpenseRepository {

    private ExpenseDao expenseDao;

    private LiveData<List<Expense>> allExpenses;
    private LiveData<Double> totalExpense;
    private LiveData<Double> totalIncome;
    private LiveData<List<CategoryTotal>> categoryTotals;

    public ExpenseRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        expenseDao = db.expenseDao();

        allExpenses = expenseDao.getAllExpenses();
        totalExpense = expenseDao.getTotalExpense();
        totalIncome = expenseDao.getTotalIncome();
        categoryTotals = expenseDao.getCategoryTotals();
    }

    public LiveData<List<Expense>> getAllExpenses() {
        return allExpenses;
    }

    public LiveData<Double> getTotalExpense() {
        return totalExpense;
    }

    public LiveData<Double> getTotalIncome() {
        return totalIncome;
    }

    public LiveData<List<CategoryTotal>> getCategoryTotals() {
        return categoryTotals;
    }

    public LiveData<List<Expense>> getExpensesFromDate(long startDate) {
        return expenseDao.getExpensesFromDate(startDate);
    }

    public LiveData<Double> getTotalExpenseFromDate(long startDate) {
        return expenseDao.getTotalExpenseFromDate(startDate);
    }

    public LiveData<Double> getTotalIncomeFromDate(long startDate) {
        return expenseDao.getTotalIncomeFromDate(startDate);
    }

    public LiveData<List<CategoryTotal>> getCategoryTotalsFromDate(long startDate) {
        return expenseDao.getCategoryTotalsFromDate(startDate);
    }

    public void insert(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                expenseDao.insert(expense);
            }
        });
    }

    public void update(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                expenseDao.update(expense);
            }
        });
    }

    public void delete(Expense expense) {
        AppDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                expenseDao.delete(expense);
            }
        });
    }

    public LiveData<List<Expense>> searchExpenses(String query) {
        return expenseDao.searchExpenses(query);
    }

    public LiveData<List<Expense>> getFilteredExpenses(long fromDate, long toDate, String category) {
        return expenseDao.getFilteredExpenses(fromDate, toDate, category);
    }

    public void deleteAllExpenses() {
        AppDatabase.databaseWriteExecutor.execute(new Runnable() {
            @Override
            public void run() {
                expenseDao.deleteAllExpenses();
            }
        });
    }
}
