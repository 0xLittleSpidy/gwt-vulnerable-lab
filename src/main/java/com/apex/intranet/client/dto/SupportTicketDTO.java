package com.apex.intranet.client.dto;

import java.io.Serializable;

public class SupportTicketDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String author;
    private String title;
    private String content;
    private String category;
    private String status;
    private String createdAt;

    public SupportTicketDTO() {
    }

    public SupportTicketDTO(long id, String author, String title, String content, String category, String status, String createdAt) {
        this.id = id;
        this.author = author;
        this.title = title;
        this.content = content;
        this.category = category;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
