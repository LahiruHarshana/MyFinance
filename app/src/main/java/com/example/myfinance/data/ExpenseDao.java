package com.example.myfinance.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insert(Expense expense);

    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("DELETE FROM expense_table")
    void deleteAll();

    @Query("SELECT * FROM expense_table ORDER BY date DESC")
    LiveData<List<Expense>> getAllExpenses();

    @Query("SELECT SUM(amount) FROM expense_table WHERE type = 'EXPENSE'")
    LiveData<Double> getTotalExpense();

    @Query("SELECT SUM(amount) FROM expense_table WHERE type = 'INCOME'")
    LiveData<Double> getTotalIncome();

    @Query("SELECT * FROM expense_table WHERE date >= :startDate ORDER BY date DESC")
    LiveData<List<Expense>> getExpensesFromDate(long startDate);

    @Query("SELECT SUM(amount) FROM expense_table WHERE type = 'EXPENSE' AND date >= :startDate")
    LiveData<Double> getTotalExpenseFromDate(long startDate);

    @Query("SELECT SUM(amount) FROM expense_table WHERE type = 'INCOME' AND date >= :startDate")
    LiveData<Double> getTotalIncomeFromDate(long startDate);

    @Query("SELECT category, SUM(amount) as total FROM expense_table WHERE type = 'EXPENSE' GROUP BY category")
    LiveData<List<CategoryTotal>> getCategoryTotals();

    @Query("SELECT category, SUM(amount) as total FROM expense_table WHERE type = 'EXPENSE' AND date >= :startDate GROUP BY category")
    LiveData<List<CategoryTotal>> getCategoryTotalsFromDate(long startDate);

    @Query("SELECT * FROM expense_table WHERE note LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY date DESC")
    LiveData<List<Expense>> searchExpenses(String query);

    @Query("SELECT * FROM expense_table WHERE date BETWEEN :fromDate AND :toDate AND (:category = 'All' OR category = :category) ORDER BY date DESC")
    LiveData<List<Expense>> getFilteredExpenses(long fromDate, long toDate, String category);

    @Query("DELETE FROM expense_table")
    void deleteAllExpenses();
}
