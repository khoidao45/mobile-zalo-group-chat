package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ContactsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewContacts;
    private List<Contact> contactList;
    private TextView tvCurrentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        dbHelper = new DatabaseHelper(this);
        listViewContacts = findViewById(R.id.listViewContacts);
        tvCurrentUser = findViewById(R.id.tvCurrentUser);
        Button btnSwitchUser = findViewById(R.id.btnSwitchUser);
        Button btnViewGroups = findViewById(R.id.btnViewGroups);

        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        String currentUser = prefs.getString("current_user", "Unknown");
        tvCurrentUser.setText("Đăng nhập: " + currentUser);

        loadContacts();

        // Long press -> Popup Menu
        listViewContacts.setOnItemLongClickListener((parent, view, position, id) -> {
            showPopupMenu(view, position);
            return true;
        });

        btnSwitchUser.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        btnViewGroups.setOnClickListener(v ->
                startActivity(new Intent(this, GroupListActivity.class))
        );
    }

    private void loadContacts() {
        contactList = dbHelper.getAllContacts();
        List<String> displayList = new ArrayList<>();
        for (Contact c : contactList) {
            displayList.add(c.getName() + "  |  " + c.getPhone());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, displayList);
        listViewContacts.setAdapter(adapter);
    }

    private void showPopupMenu(View view, int position) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.contact_popup_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_create_group) {
                startActivity(new Intent(this, SelectContactsActivity.class));
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadContacts();
    }
}