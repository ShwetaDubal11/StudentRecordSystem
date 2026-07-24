package com.example.criminalqrcode;

import androidx.appcompat.app.AppCompatActivity;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

        Button btnStudentLogin, btnAdminLogin;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            btnStudentLogin = findViewById(R.id.btnStudentLogin);
            btnAdminLogin = findViewById(R.id.btnAdminLogin);

            // Open Student Login Page
            btnStudentLogin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                }
            });

            // Open Admin Login Page
            btnAdminLogin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
                    startActivity(intent);
                }
            });
        }
    }


