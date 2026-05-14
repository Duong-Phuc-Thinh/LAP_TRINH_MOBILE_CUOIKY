package com.example.quanlychitieu.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.quanlychitieu.R;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvWelcome, tvTotalBalance, tvTotalIncome, tvTotalExpense, tvTodayExpense, tvMonthExpense;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());

        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvTodayExpense = view.findViewById(R.id.tvTodayExpense);
        tvMonthExpense = view.findViewById(R.id.tvMonthExpense);

        tvWelcome.setText("Welcome, " + sessionManager.getUsername() + "!");

        loadData();

        return view;
    }

    private void loadData() {
        int userId = sessionManager.getUserId();
        List<Transaction> transactions = dbHelper.getAllTransactions(userId);

        double totalIncome = 0;
        double totalExpense = 0;
        double todayExpense = 0;
        double monthExpense = 0;

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        for (Transaction t : transactions) {
            if (t.getType().equals("Income")) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
                if (t.getDate().equals(today)) {
                    todayExpense += t.getAmount();
                }
                if (t.getDate().startsWith(currentMonth)) {
                    monthExpense += t.getAmount();
                }
            }
        }

        double balance = totalIncome - totalExpense;

        tvTotalBalance.setText(String.format("$%.2f", balance));
        tvTotalIncome.setText(String.format("$%.2f", totalIncome));
        tvTotalExpense.setText(String.format("$%.2f", totalExpense));
        tvTodayExpense.setText(String.format("$%.2f", todayExpense));
        tvMonthExpense.setText(String.format("$%.2f", monthExpense));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}
