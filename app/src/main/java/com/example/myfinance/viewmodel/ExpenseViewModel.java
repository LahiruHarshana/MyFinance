package com.example.myfinance.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.myfinance.data.CategoryTotal;
import com.example.myfinance.data.Expense;
import com.example.myfinance.repository.ExpenseRepository;

import java.util.Calendar;
import java.util.List;

public class ExpenseViewModel extends AndroidViewModel {

    private ExpenseRepository repository;

    private MutableLiveData<Long> filterStartDate = new MutableLiveData<>(null);

    private LiveData<List<Expense>> allExpenses;
    private LiveData<Double> totalExpense;
    private LiveData<Double> totalIncome;
    private LiveData<List<CategoryTotal>> categoryTotals;

    private MutableLiveData<String> searchQuery = new MutableLiveData<>(null);
    private LiveData<List<Expense>> searchResults;

    public ExpenseViewModel(@NonNull Application application) {
        super(application);

        repository = new ExpenseRepository(application);

        allExpenses = Transformations.switchMap(filterStartDate, startDate -> {
            if (startDate == null) {
                return repository.getAllExpenses();
            } else {
                return repository.getExpensesFromDate(startDate);
            }
        });

        totalExpense = Transformations.switchMap(filterStartDate, startDate -> {
            if (startDate == null) {
                return repository.getTotalExpense();
            } else {
                return repository.getTotalExpenseFromDate(startDate);
            }
        });

        totalIncome = Transformations.switchMap(filterStartDate, startDate -> {
            if (startDate == null) {
                return repository.getTotalIncome();
            } else {
                return repository.getTotalIncomeFromDate(startDate);
            }
        });

        categoryTotals = Transformations.switchMap(filterStartDate, startDate -> {
            if (startDate == null) {
                return repository.getCategoryTotals();
            } else {
                return repository.getCategoryTotalsFromDate(startDate);
            }
        });

        searchResults = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.isEmpty()) {
                return allExpenses;
            } else {
                return repository.searchExpenses(query);
            }
        });
    }

    public void setFilterAllTime() {
        filterStartDate.setValue(null);
    }

    public void setFilterThisMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        filterStartDate.setValue(cal.getTimeInMillis());
    }

    public boolean isFilteringThisMonth() {
        return filterStartDate.getValue() != null;
    }

    public LiveData<List<Expense>> getAllExpenses() {
        return searchResults;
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

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void clearSearch() {
        searchQuery.setValue(null);
    }

    public void insert(Expense expense) {
        repository.insert(expense);
    }

    public void update(Expense expense) {
        repository.update(expense);
    }

    public void delete(Expense expense) {
        repository.delete(expense);
    }

    public LiveData<List<Expense>> getFilteredExpenses(long fromDate, long toDate, String category) {
        return repository.getFilteredExpenses(fromDate, toDate, category);
    }

    public void deleteAllExpenses() {
        repository.deleteAllExpenses();
    }
}
