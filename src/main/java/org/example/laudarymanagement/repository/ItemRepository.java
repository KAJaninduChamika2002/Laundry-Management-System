package org.example.laudarymanagement.repository;

import org.example.laudarymanagement.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}




