package com.ali.auction.controller;

import com.ali.auction.model.Item;
import com.ali.auction.repository.ItemRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemRepository itemRepository;
    private final StringRedisTemplate redisTemplate;

    public ItemController(ItemRepository itemRepository, StringRedisTemplate redisTemplate) {
        this.itemRepository = itemRepository;
        this.redisTemplate = redisTemplate;
    }

    // Create new item
    @PostMapping
    public Item createItem(@RequestBody Item item) {
        Item saved = itemRepository.save(item);

        // Initialize highest bid in Redis to startingPrice
        redisTemplate.opsForValue().set("item:" + saved.getId() + ":highestBid", String.valueOf(saved.getStartingPrice()));

        return saved;
    }

    // List all items
    @GetMapping
    public List<Item> getItems() {
        return itemRepository.findAll();
    }

    // Get highest bid from Redis
    @GetMapping("/{id}/highestBid")
    public String getHighestBid(@PathVariable Long id) {
        String bid = redisTemplate.opsForValue().get("item:" + id + ":highestBid");
        return bid != null ? bid : "No bids yet";
    }
}