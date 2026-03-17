package com.example.myapplication;

public class Group {
    private int id;
    private String name;
    private int memberCount;

    public Group(int id, String name, int memberCount) {
        this.id = id;
        this.name = name;
        this.memberCount = memberCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getMemberCount() { return memberCount; }
}