package com.example.myfinance.data;

public class CategoryTotal {

    public String category;
    public double total;

    public CategoryTotal(String category, double total) {
        this.category = category;
        this.total = total;
    }

    public String getCategory() {
        return category;
    }

    public double getTotal() {
        return total;
    }
}
