package com.grid.springboot.dto;

import lombok.Data;

@Data
public class CreatePostRequest {
    private String content;
    private Long authorId;
}