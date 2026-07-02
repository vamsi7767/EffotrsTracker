package com.dto;

 

import jakarta.validation.constraints.NotBlank;

public class RejectDto {

    @NotBlank(message = "Comments are required")
    private String comments;

    public RejectDto() {
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
