package com.example.bytestory.todo;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class AboutActivity extends AppCompatActivity {

    private TextView tvStudent, tvGroupSpec, tvDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvStudent = findViewById(R.id.tvStudent);
        tvGroupSpec = findViewById(R.id.tvGroupSpec);
        tvDate = findViewById(R.id.tvDate);

        String student = getIntent().getStringExtra("EXTRA_STUDENT");
        String groupSpec = getIntent().getStringExtra("EXTRA_GROUP_SPEC");
        String date = getIntent().getStringExtra("EXTRA_DATE");

        tvStudent.setText("Студент: " + (student != null ? student : "—"));
        tvGroupSpec.setText("Група та спеціальність: " + (groupSpec != null ? groupSpec : "—"));
        tvDate.setText("Дата виконання: " + (date != null ? date : "—"));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // закрыть текущую Activity
        return true;
    }
}