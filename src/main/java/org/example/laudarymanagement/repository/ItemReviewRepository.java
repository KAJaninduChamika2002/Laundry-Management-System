package org.example.laudarymanagement.repository;

import org.example.laudarymanagement.model.ItemReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItemReviewRepository extends JpaRepository<ItemReview, Long> {
    List<ItemReview> findByItemIdOrderByCreatedAtDesc(Long itemId);
    
    @Query("SELECT AVG(r.rating) FROM ItemReview r WHERE r.itemId = :itemId")
    Double findAverageRatingByItemId(@Param("itemId") Long itemId);
    
    @Query("SELECT COUNT(r) FROM ItemReview r WHERE r.itemId = :itemId")
    Long countByItemId(@Param("itemId") Long itemId);
}
