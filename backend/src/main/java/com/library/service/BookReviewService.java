package com.library.service;

import com.library.common.ConflictException;
import com.library.common.ForbiddenException;
import com.library.common.PageResult;
import com.library.common.ResourceNotFoundException;
import com.library.dto.BookRatingStats;
import com.library.dto.ReviewQueryRequest;
import com.library.dto.ReviewRequest;
import com.library.dto.ReviewResponse;
import com.library.entity.Book;
import com.library.entity.BookReview;
import com.library.mapper.BookMapper;
import com.library.mapper.BookReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookReviewService {

    @Autowired
    private BookReviewMapper bookReviewMapper;

    @Autowired
    private BookMapper bookMapper;

    @Transactional
    public BookReview createReview(Long userId, ReviewRequest request) {
        Book book = bookMapper.findById(request.getBookId());
        if (book == null) {
            throw new ResourceNotFoundException("图书不存在");
        }

        BookReview existing = bookReviewMapper.findByUserIdAndBookId(userId, request.getBookId());
        if (existing != null) {
            throw new ConflictException("您已对该图书发表过评论");
        }

        BookReview review = new BookReview();
        review.setUserId(userId);
        review.setBookId(request.getBookId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());

        try {
            bookReviewMapper.insert(review);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("您已对该图书发表过评论");
        }

        return review;
    }

    public PageResult<ReviewResponse> getReviewsByBookId(ReviewQueryRequest request) {
        int pageNum = (request.getPageNum() != null && request.getPageNum() >= 1) ? request.getPageNum() : 1;
        int pageSize = (request.getPageSize() != null && request.getPageSize() >= 1) ? request.getPageSize() : 10;
        if (pageSize > 100) pageSize = 100;

        int offset = (pageNum - 1) * pageSize;

        List<ReviewResponse> reviews = bookReviewMapper.findByBookIdWithUser(
                request.getBookId(), offset, pageSize);

        Long total = bookReviewMapper.countByBookId(request.getBookId());

        return PageResult.of(reviews, total, pageNum, pageSize);
    }

    public BookReview getUserReview(Long userId, Long bookId) {
        return bookReviewMapper.findByUserIdAndBookId(userId, bookId);
    }

    @Transactional
    public void deleteReview(Long reviewId, Long userId, Integer role) {
        BookReview review = bookReviewMapper.findById(reviewId);
        if (review == null) {
            throw new ResourceNotFoundException("评论不存在");
        }

        boolean isAdmin = (role != null && role == 1);
        boolean isOwner = review.getUserId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("无权限删除该评论");
        }

        bookReviewMapper.deleteById(reviewId);
    }

    public BookRatingStats getBookRatingStats(Long bookId) {
        BookRatingStats stats = bookReviewMapper.findRatingStatsByBookId(bookId);
        if (stats == null) {
            stats = new BookRatingStats();
            stats.setBookId(bookId);
            stats.setReviewCount(0L);
        }
        return stats;
    }

    public List<BookRatingStats> getBooksRatingStats(List<Long> bookIds) {
        return bookReviewMapper.findRatingStatsByBookIds(bookIds);
    }
}
