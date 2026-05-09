package com.library.controller;

import com.library.common.PageResult;
import com.library.common.Result;
import com.library.dto.ReviewQueryRequest;
import com.library.dto.ReviewRequest;
import com.library.dto.ReviewResponse;
import com.library.entity.BookReview;
import com.library.service.BookReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private BookReviewService bookReviewService;

    @PostMapping
    public Result<BookReview> createReview(@Valid @RequestBody ReviewRequest request,
                                            HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        BookReview review = bookReviewService.createReview(userId, request);
        return Result.success(review);
    }

    @GetMapping
    public Result<PageResult<ReviewResponse>> getReviews(@Valid ReviewQueryRequest request) {
        PageResult<ReviewResponse> result = bookReviewService.getReviewsByBookId(request);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<BookReview> getMyReview(@RequestParam Long bookId,
                                            HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        BookReview review = bookReviewService.getUserReview(userId, bookId);
        return Result.success(review);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(@PathVariable Long id,
                                      HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("userId");
        Integer role = (Integer) httpReq.getAttribute("role");
        bookReviewService.deleteReview(id, userId, role);
        return Result.success();
    }
}
