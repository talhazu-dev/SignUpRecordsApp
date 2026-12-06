package com.example.signuprecordsapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etConfirmPassword, etRegDate;
    private Spinner spRollNo;
    private DBHelper dbHelper;
    private FirebaseCrashlytics fc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        fc = FirebaseCrashlytics.getInstance();

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etRegDate = findViewById(R.id.etRegDate);
        spRollNo = findViewById(R.id.spRollNo);
        Button btnSignUp = findViewById(R.id.btnSignUp);
        Button btnViewRecords = findViewById(R.id.btnViewRecords);
        Button btnTestCrash = findViewById(R.id.btnTestCrash);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.roll_numbers, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRollNo.setAdapter(adapter);

        etRegDate.setOnClickListener(v -> showDatePicker());
        btnSignUp.setOnClickListener(v -> performSignUp());
        btnViewRecords.setOnClickListener(v -> {
            fc.log("View saved records tapped");
            startActivity(new Intent(this, RecordsActivity.class));
        });

        btnTestCrash.setOnClickListener(v -> {
            fc.log("Test Crash tapped");
            throw new RuntimeException("Test Crash");
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, y, m, d) -> etRegDate.setText(String.format("%02d/%02d/%d", d, m + 1, y)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void performSignUp() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();
        String rollNo = spRollNo.getSelectedItem().toString();
        String regDate = etRegDate.getText().toString().trim();

        fc.setUserId(username);
        fc.setCustomKey("rollNo", rollNo);
        fc.log("SignUp tapped");

        if (username.length() < 3 || username.contains(" ")) {
            etUsername.setError("Min 3 chars, no spaces");
            etUsername.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Minimum 6 characters");
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }
        if (spRollNo.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a Roll No", Toast.LENGTH_SHORT).show();
            return;
        }
        if (regDate.isEmpty()) {
            etRegDate.setError("Select registration date");
            return;
        }
        if (dbHelper.isDuplicate(username, rollNo)) {
            etUsername.setError("Username or Roll No already exists");
            etUsername.requestFocus();
            return;
        }

        try {
            dbHelper.insertUser(new User(username, password, rollNo, regDate));
            fc.log("Saved to SQLite");
            Toast.makeText(this, "SignUp Successful!", Toast.LENGTH_SHORT).show();

            etUsername.setText("");
            etPassword.setText("");
            etConfirmPassword.setText("");
            etRegDate.setText("");
            spRollNo.setSelection(0);

            startActivity(new Intent(this, RecordsActivity.class));
        } catch (Exception e) {
            fc.recordException(e);
        }
    }
}