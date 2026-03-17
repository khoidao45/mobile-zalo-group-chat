package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class SelectContactsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewSelect;
    private Button btnCreateGroup;
    private List<Contact> contactList;
    private boolean[] checkedItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_contacts);

        dbHelper = new DatabaseHelper(this);
        listViewSelect = findViewById(R.id.listViewSelectContacts);
        btnCreateGroup = findViewById(R.id.btnCreateGroup);

        // Lấy user hiện tại để loại ra khỏi danh sách chọn
        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        String currentUser = prefs.getString("current_user", "Unknown");

        // Chỉ hiện contacts KHÁC với user đang đăng nhập
        List<Contact> allContacts = dbHelper.getAllContacts();
        contactList = new ArrayList<>();
        for (Contact c : allContacts) {
            if (!c.getName().equals(currentUser)) {
                contactList.add(c);
            }
        }

        checkedItems = new boolean[contactList.size()];

        String[] names = new String[contactList.size()];
        for (int i = 0; i < contactList.size(); i++) {
            names[i] = contactList.get(i).getName() + " - " + contactList.get(i).getPhone();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_multiple_choice, names);
        listViewSelect.setAdapter(adapter);
        listViewSelect.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        listViewSelect.setOnItemClickListener((parent, view, position, id) -> {
            checkedItems[position] = listViewSelect.isItemChecked(position);
        });

        btnCreateGroup.setOnClickListener(v -> showCreateGroupDialog(currentUser));
    }

    private void showCreateGroupDialog(String currentUser) {
        List<Integer> selectedIds = new ArrayList<>();
        for (int i = 0; i < checkedItems.length; i++) {
            if (checkedItems[i]) selectedIds.add(contactList.get(i).getId());
        }

        if (selectedIds.isEmpty()) {
            Toast.makeText(this, "Vui long chon it nhat 1 thanh vien!", Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText input = new EditText(this);
        input.setHint("Nhap ten nhom");

        new AlertDialog.Builder(this)
                .setTitle("Tao nhom chat")
                .setMessage("Da chon " + selectedIds.size() + " thanh vien")
                .setView(input)
                .setPositiveButton("Tao", (dialog, which) -> {
                    String groupName = input.getText().toString().trim();
                    if (groupName.isEmpty()) {
                        Toast.makeText(this, "Ten nhom khong duoc de trong!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Thêm chính user hiện tại vào nhóm luôn
                    Contact selfContact = dbHelper.getContactByName(currentUser);
                    if (selfContact != null && !selectedIds.contains(selfContact.getId())) {
                        selectedIds.add(0, selfContact.getId());
                    }
                    long gId = dbHelper.createGroup(groupName, selectedIds);
                    if (gId > 0) {
                        Toast.makeText(this, "Tao nhom \"" + groupName + "\" thanh cong!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Loi khi tao nhom!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Huy", null)
                .show();
    }
}