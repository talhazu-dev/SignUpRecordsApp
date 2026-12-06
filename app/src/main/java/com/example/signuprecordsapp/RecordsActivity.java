package com.example.signuprecordsapp;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.util.ArrayList;

public class RecordsActivity extends AppCompatActivity {

    private TextView tvCount, tvEmpty;
    private ListView listViewRecords;
    private DBHelper dbHelper;
    private FirebaseCrashlytics fc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        dbHelper = new DBHelper(this);
        fc = FirebaseCrashlytics.getInstance();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Registered Users");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        listViewRecords = findViewById(R.id.listViewRecords);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fc.log("RecordsActivity opened");
        loadRecords();
    }

    private void loadRecords() {
        ArrayList<User> list = new ArrayList<>();
        try {
            list = dbHelper.getAllUsers();
        } catch (Exception e) {
            fc.recordException(e);
        }

        tvCount.setText("Total records: " + list.size());
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);

        ArrayAdapter<User> adapter = new ArrayAdapter<User>(this, R.layout.item_record, list) {
            @NonNull
            @Override
            public View getView(int pos, @Nullable View view, @NonNull ViewGroup parent) {
                if (view == null) {
                    view = getLayoutInflater().inflate(R.layout.item_record, parent, false);
                }
                User u = getItem(pos);
                TextView tvAvatar = view.findViewById(R.id.tvAvatar);
                TextView tvUser = view.findViewById(R.id.tvItemUsername);
                TextView tvRoll = view.findViewById(R.id.tvItemRollNo);
                TextView tvDate = view.findViewById(R.id.tvItemRegDate);

                if (u != null) {
                    tvAvatar.setText(u.username.substring(0, 1).toUpperCase());
                    tvUser.setText(u.username);
                    tvRoll.setText("Roll No: " + u.rollNo);
                    tvDate.setText("Registered: " + u.regDate);
                }
                return view;
            }
        };
        listViewRecords.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}