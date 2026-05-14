package com.example.quanlychitieu.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapters.TransactionAdapter;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.utils.SessionManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsFragment extends Fragment {

    private TextView tvTopCategory, tvRatioText;
    private ProgressBar pbExpenseRatio;
    private RecyclerView rvTopExpenses;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());

        tvTopCategory = view.findViewById(R.id.tvTopCategory);
        tvRatioText = view.findViewById(R.id.tvRatioText);
        pbExpenseRatio = view.findViewById(R.id.pbExpenseRatio);
        rvTopExpenses = view.findViewById(R.id.rvTopExpenses);

        rvTopExpenses.setLayoutManager(new LinearLayoutManager(getContext()));

        loadStatistics();

        return view;
    }

    private void loadStatistics() {
        int userId = sessionManager.getUserId();
        List<Transaction> allTransactions = dbHelper.getAllTransactions(userId);

        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> categoryMap = new HashMap<>();
        List<Transaction> expensesOnly = new ArrayList<>();

        for (Transaction t : allTransactions) {
            if (t.getType().equals("Income")) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
                expensesOnly.add(t);
                categoryMap.put(t.getCategory(), categoryMap.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
            }
        }

        // Top Category
        String topCategory = "N/A";
        double maxAmount = 0;
        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            if (entry.getValue() > maxAmount) {
                maxAmount = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        tvTopCategory.setText("Most spent on: " + topCategory + " ($" + String.format("%.2f", maxAmount) + ")");

        // Expense Ratio
        int ratio = 0;
        if (totalIncome > 0) {
            ratio = (int) ((totalExpense / totalIncome) * 100);
        } else if (totalExpense > 0) {
            ratio = 100;
        }
        pbExpenseRatio.setProgress(Math.min(ratio, 100));
        tvRatioText.setText("Expense/Income: " + ratio + "%");

        // Top 5 Expenses
        Collections.sort(expensesOnly, (t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()));
        List<Transaction> top5 = expensesOnly.subList(0, Math.min(expensesOnly.size(), 5));

        TransactionAdapter adapter = new TransactionAdapter(top5, transaction -> {});
        rvTopExpenses.setAdapter(adapter);
    }
}
