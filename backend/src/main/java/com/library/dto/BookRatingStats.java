package com.library.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BookRatingStats {
    private Long bookId;
    private BigDecimal avgRating;
    private Long reviewCount;
}
