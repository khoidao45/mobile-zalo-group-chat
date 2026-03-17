package com.example.myapplication;

public class Message {
    private int id;
    private int groupId;
    private String sender;
    private String content;
    private String time;

    public Message(int id, int groupId, String sender, String content, String time) {
        this.id = id;
        this.groupId = groupId;
        this.sender = sender;
        this.content = content;
        this.time = time;
    }

    public int getId() { return id; }
    public int getGroupId() { return groupId; }
    public String getSender() { return sender; }
    public String getContent() { return content; }
    public String getTime() { return time; }
}