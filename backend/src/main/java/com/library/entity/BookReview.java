package com.library.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookReview {
    private Long id;
    private Long userId;
    private Long bookId;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;
}
