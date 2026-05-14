package com.example.quanlychitieu.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quanlychitieu.R;
import com.example.quanlychitieu.activities.AddTransactionActivity;
import com.example.quanlychitieu.adapters.TransactionAdapter;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class TransactionFragment extends Fragment {

    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private EditText etSearch;
    private TextView tvEmptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaction, container, false);

        dbHelper = new DatabaseHelper(getContext());
        sessionManager = new SessionManager(getContext());

        rvTransactions = view.findViewById(R.id.rvTransactions);
        etSearch = view.findViewById(R.id.etSearch);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        FloatingActionButton fabAdd = view.findViewById(R.id.fabAdd);

        rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, transaction -> {
            Intent intent = new Intent(getContext(), AddTransactionActivity.class);
            intent.putExtra("transId", transaction.getId());
            startActivity(intent);
        });
        rvTransactions.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddTransactionActivity.class));
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadTransactions();

        return view;
    }

    private void loadTransactions() {
        transactionList = dbHelper.getAllTransactions(sessionManager.getUserId());
        if (transactionList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
        adapter.updateList(transactionList);
    }

    private void filter(String text) {
        List<Transaction> filteredList = new ArrayList<>();
        for (Transaction item : transactionList) {
            if (item.getTitle().toLowerCase().contains(text.toLowerCase()) || 
                item.getCategory().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }
}
