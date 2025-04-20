package org.example.laudarymanagement.controller;

import jakarta.validation.Valid;
import org.example.laudarymanagement.model.Item;
import org.example.laudarymanagement.model.ItemReview;
import org.example.laudarymanagement.repository.ItemRepository;
import org.example.laudarymanagement.repository.ItemReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemsController {

    private final ItemRepository itemRepository;
    private final ItemReviewRepository itemReviewRepository;

    public ItemsController(ItemRepository itemRepository, ItemReviewRepository itemReviewRepository) {
        this.itemRepository = itemRepository;
        this.itemReviewRepository = itemReviewRepository;
    }

    @GetMapping
    public List<Item> list() {
        return itemRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Item> create(@Valid @RequestBody Item item) {
        Item saved = itemRepository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable Long id, @Valid @RequestBody Item incoming) {
        Optional<Item> existingOpt = itemRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Item existing = existingOpt.get();
        existing.setName(incoming.getName());
        existing.setDescription(incoming.getDescription());
        existing.setImageUrl(incoming.getImageUrl());
        Item saved = itemRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!itemRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        itemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Review endpoints
    @GetMapping("/{id}/reviews")
    public List<ItemReview> getReviews(@PathVariable Long id) {
        return itemReviewRepository.findByItemIdOrderByCreatedAtDesc(id);
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ItemReview> addReview(@PathVariable Long id, @Valid @RequestBody ItemReview review) {
        Optional<Item> itemOpt = itemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        review.setItemId(id);
        ItemReview savedReview = itemReviewRepository.save(review);
        
        // Update item's average rating and total reviews
        updateItemRating(id);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(savedReview);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        Optional<ItemReview> reviewOpt = itemReviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        ItemReview review = reviewOpt.get();
        Long itemId = review.getItemId();
        itemReviewRepository.deleteById(reviewId);
        
        // Update item's average rating and total reviews
        updateItemRating(itemId);
        
        return ResponseEntity.noContent().build();
    }

    private void updateItemRating(Long itemId) {
        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (itemOpt.isPresent()) {
            Item item = itemOpt.get();
            Double averageRating = itemReviewRepository.findAverageRatingByItemId(itemId);
            Long totalReviews = itemReviewRepository.countByItemId(itemId);
            
            item.setAverageRating(averageRating != null ? averageRating : 0.0);
            item.setTotalReviews(totalReviews.intValue());
            itemRepository.save(item);
        }
    }
}


