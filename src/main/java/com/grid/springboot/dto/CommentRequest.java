package com.grid.springboot.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private Long authorId;
    private int depthLevel;
    private boolean isBot;
    private Long botId;
    private Long humanId;
}