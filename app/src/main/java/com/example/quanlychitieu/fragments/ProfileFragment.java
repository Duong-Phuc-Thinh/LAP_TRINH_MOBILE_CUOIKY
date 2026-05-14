package com.example.quanlychitieu.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.quanlychitieu.R;
import com.example.quanlychitieu.activities.LoginActivity;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.utils.SessionManager;

public class ProfileFragment extends Fragment {

    private TextView tvUsername, tvTotalTransactions;
    private Button btnLogout;
    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(getContext());
        dbHelper = new DatabaseHelper(getContext());

        tvUsername = view.findViewById(R.id.tvProfileUsername);
        tvTotalTransactions = view.findViewById(R.id.tvTotalTransactions);
        btnLogout = view.findViewById(R.id.btnLogout);

        tvUsername.setText(sessionManager.getUsername());
        
        int total = dbHelper.getAllTransactions(sessionManager.getUserId()).size();
        tvTotalTransactions.setText(String.valueOf(total));

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
