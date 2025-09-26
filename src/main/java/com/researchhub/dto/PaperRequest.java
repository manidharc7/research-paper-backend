package com.researchhub.dto;

import jakarta.validation.constraints.NotBlank;

public class PaperRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Abstract is required")
    private String abstractText;
    
    private String fileName;
    
    // Constructors
    public PaperRequest() {}
    
    public PaperRequest(String title, String abstractText, String fileName) {
        this.title = title;
        this.abstractText = abstractText;
        this.fileName = fileName;
    }
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}
