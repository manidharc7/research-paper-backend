package com.researchhub.service;

import com.researchhub.dto.ReviewRequest;
import com.researchhub.entity.Paper;
import com.researchhub.entity.Review;
import com.researchhub.entity.User;
import com.researchhub.repository.PaperRepository;
import com.researchhub.repository.ReviewRepository;
import com.researchhub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private PaperRepository paperRepository;
    
    @Autowired
    private UserRepository userRepository;

    public Review createReview(ReviewRequest reviewRequest, Long paperId, Long reviewerId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Paper not found"));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        // Check if review already exists
        Optional<Review> existingReview = reviewRepository.findByPaperIdAndReviewerId(paperId, reviewerId);
        if (existingReview.isPresent()) {
            throw new RuntimeException("Review already exists for this paper");
        }

        Review review = new Review();
        review.setPaper(paper);
        review.setReviewer(reviewer);
        review.setFeedback(reviewRequest.getFeedback());
        review.setRating(reviewRequest.getRating());
        review.setStatus(Review.Status.COMPLETED);

        return reviewRepository.save(review);
    }

    public Review updateReview(Long id, ReviewRequest reviewRequest) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        
        review.setFeedback(reviewRequest.getFeedback());
        review.setRating(reviewRequest.getRating());
        review.setStatus(Review.Status.COMPLETED);
        
        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByReviewer(Long reviewerId) {
        return reviewRepository.findByReviewerId(reviewerId);
    }

    public List<Review> getReviewsByPaper(Long paperId) {
        return reviewRepository.findByPaperId(paperId);
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    public long getReviewCountByStatus(Review.Status status) {
        return reviewRepository.countByStatus(status);
    }

    public void assignReviewerToPaper(Long paperId, Long reviewerId) {
        Paper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new RuntimeException("Paper not found"));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        // Check if already assigned
        Optional<Review> existingReview = reviewRepository.findByPaperIdAndReviewerId(paperId, reviewerId);
        if (existingReview.isPresent()) {
            throw new RuntimeException("Reviewer already assigned to this paper");
        }

        Review review = new Review();
        review.setPaper(paper);
        review.setReviewer(reviewer);
        review.setStatus(Review.Status.PENDING);
        
        reviewRepository.save(review);
        
        // Update paper status
        paper.setStatus(Paper.Status.UNDER_REVIEW);
        paperRepository.save(paper);
    }
}
