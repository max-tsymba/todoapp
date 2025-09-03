package com.example.bytestory.todo;

public class DataModel {

    private int id;
    private String title;
    private String date;
    private String time;

    public DataModel(int id, String title, String date, String time) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
    }

    // Удобный конструктор для временных задач (ещё без id)
    public DataModel(String title, String date, String time) {
        this(-1, title, date, time);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

}
