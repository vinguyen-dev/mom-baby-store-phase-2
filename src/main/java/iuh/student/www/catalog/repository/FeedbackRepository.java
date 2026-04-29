package iuh.student.www.catalog.repository;

import iuh.student.www.catalog.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByRatingLessThan(int rating);
}