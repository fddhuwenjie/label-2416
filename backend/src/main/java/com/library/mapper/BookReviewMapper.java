package com.library.mapper;

import com.library.dto.BookRatingStats;
import com.library.dto.ReviewResponse;
import com.library.entity.BookReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookReviewMapper {

    BookReview findById(@Param("id") Long id);

    BookReview findByUserIdAndBookId(@Param("userId") Long userId, @Param("bookId") Long bookId);

    int insert(BookReview review);

    int deleteById(@Param("id") Long id);

    List<ReviewResponse> findByBookIdWithUser(@Param("bookId") Long bookId,
                                                @Param("offset") Integer offset,
                                                @Param("limit") Integer limit);

    Long countByBookId(@Param("bookId") Long bookId);

    BookRatingStats findRatingStatsByBookId(@Param("bookId") Long bookId);

    List<BookRatingStats> findRatingStatsByBookIds(@Param("bookIds") List<Long> bookIds);
}
