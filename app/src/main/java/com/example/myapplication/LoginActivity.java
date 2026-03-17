package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // Danh sách user giả để demo
    private static final String[] USERS = {
            "Nguyen Van A", "Tran Thi B", "Le Van C", "Pham Thi D", "Hoang Van E"
    };
    private static final String[] AVATARS = { "🧑", "👩", "👦", "👧", "🧔" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Spinner spinnerUser = findViewById(R.id.spinnerUser);
        Button btnLogin = findViewById(R.id.btnLogin);

        // Build display list
        String[] displayNames = new String[USERS.length];
        for (int i = 0; i < USERS.length; i++) {
            displayNames[i] = AVATARS[i] + "  " + USERS[i];
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, displayNames);
        spinnerUser.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> {
            int pos = spinnerUser.getSelectedItemPosition();
            String selectedUser = USERS[pos];

            // Lưu user hiện tại vào SharedPreferences
            SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
            prefs.edit()
                    .putString("current_user", selectedUser)
                    .putInt("current_user_id", pos + 1) // id từ 1-5 khớp với DB
                    .apply();

            Intent intent = new Intent(LoginActivity.this, ContactsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}