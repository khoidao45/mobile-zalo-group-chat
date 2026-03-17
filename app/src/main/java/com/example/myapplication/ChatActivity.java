package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class ChatActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewMessages;
    private EditText etMessage;
    private Button btnSend;
    private List<String> messageList;
    private ArrayAdapter<String> adapter;

    private String currentUser;
    private int groupId;
    private String groupName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        dbHelper = new DatabaseHelper(this);
        listViewMessages = findViewById(R.id.listViewMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        // Lấy thông tin từ intent
        groupId = getIntent().getIntExtra("group_id", -1);
        groupName = getIntent().getStringExtra("group_name");
        setTitle("Nhóm: " + groupName);

        // Lấy user hiện tại
        SharedPreferences prefs = getSharedPreferences("ChatApp", MODE_PRIVATE);
        currentUser = prefs.getString("current_user", "Unknown");

        // Load tin nhắn từ DB
        messageList = new ArrayList<>();
        loadMessages();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, messageList);
        listViewMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        messageList.clear();
        List<Message> msgs = dbHelper.getMessages(groupId);
        for (Message m : msgs) {
            // Hiển thị khác nhau cho tin của mình vs người khác
            if (m.getSender().equals(currentUser)) {
                messageList.add("Tôi: " + m.getContent() + "\n" + m.getTime());
            } else {
                messageList.add(m.getSender() + ": " + m.getContent() + "\n" + m.getTime());
            }
        }
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        String time = new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()).format(new Date());
        dbHelper.saveMessage(groupId, currentUser, text, time);

        etMessage.setText("");
        loadMessages();
        adapter.notifyDataSetChanged();

        // Scroll xuống tin nhắn mới nhất
        listViewMessages.setSelection(messageList.size() - 1);
    }
}