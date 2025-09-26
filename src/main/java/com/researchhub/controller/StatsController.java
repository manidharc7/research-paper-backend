package com.researchhub.controller;

import com.researchhub.entity.Paper;
import com.researchhub.entity.Review;
import com.researchhub.entity.User;
import com.researchhub.service.PaperService;
import com.researchhub.service.ReviewService;
import com.researchhub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private PaperService paperService;
    
    @Autowired
    private ReviewService reviewService;

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("totalPapers", paperService.getAllPapers().size());
        stats.put("pendingReviews", reviewService.getReviewCountByStatus(Review.Status.PENDING));
        stats.put("needsAssignment", paperService.getPaperCountByStatus(Paper.Status.SUBMITTED));
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/author")
    public ResponseEntity<Map<String, Object>> getAuthorStats(Authentication authentication) {
        Long authorId = ((User) authentication.getPrincipal()).getId();
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("submitted", paperService.getPaperCountByStatus(Paper.Status.SUBMITTED));
        stats.put("underReview", paperService.getPaperCountByStatus(Paper.Status.UNDER_REVIEW));
        stats.put("approved", paperService.getPaperCountByStatus(Paper.Status.APPROVED));
        stats.put("rejected", paperService.getPaperCountByStatus(Paper.Status.REJECTED));
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/reviewer")
    public ResponseEntity<Map<String, Object>> getReviewerStats(Authentication authentication) {
        Long reviewerId = ((User) authentication.getPrincipal()).getId();
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("assigned", reviewService.getReviewsByReviewer(reviewerId).size());
        stats.put("completed", reviewService.getReviewCountByStatus(Review.Status.COMPLETED));
        stats.put("pending", reviewService.getReviewCountByStatus(Review.Status.PENDING));
        
        return ResponseEntity.ok(stats);
    }
}
