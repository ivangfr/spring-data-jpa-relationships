package com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.service;

import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.exception.ReviewerNotFoundException;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.model.Reviewer;
import com.ivanfranchin.springdatajparelationships.manytomany.simplepkextracolumn.repository.ReviewerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ReviewerService {

  private final ReviewerRepository reviewerRepository;

  public Reviewer validateAndGetReviewer(Long id) {
    return reviewerRepository.findById(id).orElseThrow(() -> new ReviewerNotFoundException(id));
  }

  public Reviewer saveReviewer(Reviewer reviewer) {
    return reviewerRepository.save(reviewer);
  }

  public void deleteReviewer(Reviewer reviewer) {
    reviewerRepository.delete(reviewer);
  }
}
