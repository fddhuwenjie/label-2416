package com.library.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewResponse {
    private Long id;
    private Long userId;
    private Long bookId;
    private Integer rating;
    private String content;
    private LocalDateTime createTime;
    private String nickname;
}
