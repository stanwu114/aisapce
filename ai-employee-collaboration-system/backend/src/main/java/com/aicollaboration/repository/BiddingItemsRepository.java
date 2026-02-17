package com.aicollaboration.repository;

import com.aicollaboration.entity.BiddingItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BiddingItemsRepository extends JpaRepository<BiddingItems, UUID> {
}
