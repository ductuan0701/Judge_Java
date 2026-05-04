package com.judge.models;

public class Problem {
    private int id;
    private String title;
    private String contentText;
    private String imageUrl;
    private int timeLimit;
    private int memoryLimit;
    private String checkerCode;
    private String checkerLanguage;

    public Problem() {}

    public Problem(int id, String title, String contentText, String imageUrl, int timeLimit, int memoryLimit, String checkerCode, String checkerLanguage) {
        this.id = id;
        this.title = title;
        this.contentText = contentText;
        this.imageUrl = imageUrl;
        this.timeLimit = timeLimit;
        this.memoryLimit = memoryLimit;
        this.checkerCode = checkerCode;
        this.checkerLanguage = checkerLanguage;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContentText() { return contentText; }
    public void setContentText(String contentText) { this.contentText = contentText; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public int getTimeLimit() { return timeLimit; }
    public void setTimeLimit(int timeLimit) { this.timeLimit = timeLimit; }
    
    public int getMemoryLimit() { return memoryLimit; }
    public void setMemoryLimit(int memoryLimit) { this.memoryLimit = memoryLimit; }
    
    public String getCheckerCode() { return checkerCode; }
    public void setCheckerCode(String checkerCode) { this.checkerCode = checkerCode; }
    
    public String getCheckerLanguage() { return checkerLanguage; }
    public void setCheckerLanguage(String checkerLanguage) { this.checkerLanguage = checkerLanguage; }
}
