package com.example.dailyplanner;

import java.io.Serializable;

public class Task implements Serializable {
    private int id;
    private String title;
    private String description;
    private String date;
    private String time;
    private boolean isDone;

    public Task(int id, String title, String description, String date, String time, boolean isDone) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.isDone = isDone;
    }

    public Task(String title, String description, String date, String time, boolean isDone) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.isDone = isDone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }
}