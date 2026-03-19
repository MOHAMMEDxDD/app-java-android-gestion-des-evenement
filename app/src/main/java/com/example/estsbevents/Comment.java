package com.example.estsbevents;

public class Comment {
    public String commentId;
    public String userId;
    public String userName;
    public String text;

    public Comment() {} // Firebase needs this

    public Comment(String commentId, String userId, String userName, String text) {
        this.commentId = commentId;
        this.userId = userId;
        this.userName = userName;
        this.text = text;
    }
}