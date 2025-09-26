package com.researchhub.controller;

import com.researchhub.dto.ReviewRequest;
import com.researchhub.entity.Review;
import com.researchhub.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/paper/{paperId}")
    public ResponseEntity<Review> createReview(
            @PathVariable Long paperId,
            @Valid @RequestBody ReviewRequest reviewRequest,
            Authentication authentication) {
        
        Long reviewerId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Review review = reviewService.createReview(reviewRequest, paperId, reviewerId);
        return ResponseEntity.ok(review);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Review> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest reviewRequest,
            Authentication authentication) {
        
        Long reviewerId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Review existingReview = reviewService.getReviewById(id);
        
        // Check if user is the reviewer or admin
        if (!existingReview.getReviewer().getId().equals(reviewerId) && 
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).build();
        }
        
        Review review = reviewService.updateReview(id, reviewRequest);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<List<Review>> getMyReviews(Authentication authentication) {
        Long reviewerId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        List<Review> reviews = reviewService.getReviewsByReviewer(reviewerId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/paper/{paperId}")
    public ResponseEntity<List<Review>> getReviewsByPaper(@PathVariable Long paperId) {
        List<Review> reviews = reviewService.getReviewsByPaper(paperId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        Review review = reviewService.getReviewById(id);
        return ResponseEntity.ok(review);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id, Authentication authentication) {
        Long reviewerId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Review review = reviewService.getReviewById(id);
        
        // Check if user is the reviewer or admin
        if (!review.getReviewer().getId().equals(reviewerId) && 
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).build();
        }
        
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/assign/{paperId}/{reviewerId}")
    public ResponseEntity<Void> assignReviewer(
            @PathVariable Long paperId,
            @PathVariable Long reviewerId) {
        
        reviewService.assignReviewerToPaper(paperId, reviewerId);
        return ResponseEntity.ok().build();
    }
}
