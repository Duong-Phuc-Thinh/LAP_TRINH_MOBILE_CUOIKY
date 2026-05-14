package com.example.quanlychitieu.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quanlychitieu.R;
import com.example.quanlychitieu.database.DatabaseHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.utils.SessionManager;
import java.util.Calendar;

public class AddTransactionActivity extends AppCompatActivity {

    private TextView tvHeader;
    private RadioGroup rgType;
    private RadioButton rbExpense, rbIncome;
    private EditText etTitle, etAmount, etDate, etNote;
    private Spinner spCategory;
    private Button btnSave, btnDelete;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int transactionId = -1;
    private String[] expenseCategories = {"Eating", "Transport", "Shopping", "Learning", "Entertainment", "Bills", "Other"};
    private String[] incomeCategories = {"Salary", "Bonus", "Side Job", "Gift", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupSpinner("Expense");

        // Check if editing
        if (getIntent().hasExtra("transId")) {
            transactionId = getIntent().getIntExtra("transId", -1);
            loadTransactionData();
            tvHeader.setText("Edit Transaction");
            btnDelete.setVisibility(View.VISIBLE);
        }

        etDate.setOnClickListener(v -> showDatePicker());
        
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbExpense) {
                setupSpinner("Expense");
            } else {
                setupSpinner("Income");
            }
        });

        btnSave.setOnClickListener(v -> saveTransaction());
        btnDelete.setOnClickListener(v -> {
            dbHelper.deleteTransaction(transactionId);
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void initViews() {
        tvHeader = findViewById(R.id.tvHeader);
        rgType = findViewById(R.id.rgType);
        rbExpense = findViewById(R.id.rbExpense);
        rbIncome = findViewById(R.id.rbIncome);
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etNote = findViewById(R.id.etNote);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupSpinner(String type) {
        String[] categories = type.equals("Expense") ? expenseCategories : incomeCategories;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            String date = year1 + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + String.format("%02d", dayOfMonth);
            etDate.setText(date);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void loadTransactionData() {
        // In a real app, you'd fetch from DB by ID. 
        // For simplicity, let's assume we pass all data or fetch it here.
        // We'll fetch from DB using the ID.
        java.util.List<Transaction> all = dbHelper.getAllTransactions(sessionManager.getUserId());
        for (Transaction t : all) {
            if (t.getId() == transactionId) {
                etTitle.setText(t.getTitle());
                etAmount.setText(String.valueOf(t.getAmount()));
                etDate.setText(t.getDate());
                etNote.setText(t.getNote());
                if (t.getType().equals("Income")) {
                    rbIncome.setChecked(true);
                    setupSpinner("Income");
                } else {
                    rbExpense.setChecked(true);
                    setupSpinner("Expense");
                }
                // Set category selection (simplified)
                break;
            }
        }
    }

    private void saveTransaction() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String note = etNote.getText().toString().trim();
        String type = rbIncome.isChecked() ? "Income" : "Expense";
        String category = spCategory.getSelectedItem().toString();

        if (title.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        Transaction t = new Transaction(transactionId, title, amount, type, category, note, date, sessionManager.getUserId());

        if (transactionId == -1) {
            dbHelper.addTransaction(t);
            Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.updateTransaction(t);
            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
