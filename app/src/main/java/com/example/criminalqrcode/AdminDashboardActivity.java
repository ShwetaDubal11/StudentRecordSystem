package com.example.criminalqrcode;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    Button buttonAdd, buttonUpdate, buttonView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize buttons
        buttonAdd = findViewById(R.id.buttonAddStudent);
        buttonUpdate = findViewById(R.id.buttonUpdateStudent);
        buttonView = findViewById(R.id.buttonViewStudent);

        // Navigate to Add Student Page
        buttonAdd.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AddStudentActivity.class);
            startActivity(intent);
        });

        // Navigate to Update Student Page
        buttonUpdate.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, UpdateStudentActivity.class);
            startActivity(intent);
        });

        // Navigate to View Student Page
        buttonView.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ViewStudentActivity.class);
            startActivity(intent);
        });
    }
}
