package com.ali.auction.repository;

import com.ali.auction.model.Bid;
import com.ali.auction.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByItemOrderByAmountDesc(Item item);
}