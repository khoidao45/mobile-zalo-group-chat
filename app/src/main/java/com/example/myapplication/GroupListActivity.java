package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class GroupListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewGroups;
    private List<Group> groupList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_list);

        dbHelper = new DatabaseHelper(this);
        listViewGroups = findViewById(R.id.listViewGroups);

        loadGroups();

        listViewGroups.setOnItemClickListener((parent, view, position, id) -> {
            Group group = groupList.get(position);
            Intent intent = new Intent(GroupListActivity.this, ChatActivity.class);
            intent.putExtra("group_id", group.getId());
            intent.putExtra("group_name", group.getName());
            startActivity(intent);
        });
    }

    private void loadGroups() {
        // Lấy user hiện tại
        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        String currentUser = prefs.getString("current_user", "Unknown");

        // Chỉ load nhóm mà user này là thành viên
        groupList = dbHelper.getGroupsForUser(currentUser);

        if (groupList.isEmpty()) {
            Toast.makeText(this, "Ban chua co nhom nao!", Toast.LENGTH_SHORT).show();
        }

        List<String> display = new ArrayList<>();
        for (Group g : groupList) {
            display.add(g.getName() + "  (" + g.getMemberCount() + " thanh vien)");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, display);
        listViewGroups.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGroups();
    }
}