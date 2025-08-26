package com.ali.auction.controller;

import com.ali.auction.model.Bid;
import com.ali.auction.model.Item;
import com.ali.auction.model.User;
import com.ali.auction.repository.BidRepository;
import com.ali.auction.repository.ItemRepository;
import com.ali.auction.repository.UserRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    private final BidRepository bidRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;

    public BidController(BidRepository bidRepository, ItemRepository itemRepository,
                         UserRepository userRepository, StringRedisTemplate redisTemplate) {
        this.bidRepository = bidRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping
    public String placeBid(@RequestParam Long userId,
                           @RequestParam Long itemId,
                           @RequestParam double amount) {

        Optional<User> userOpt = userRepository.findById(userId);
        Optional<Item> itemOpt = itemRepository.findById(itemId);

        if (userOpt.isEmpty() || itemOpt.isEmpty()) {
            return "Invalid user or item ID";
        }

        Item item = itemOpt.get();
        User user = userOpt.get();

        // Get current highest bid from Redis
        String key = "item:" + item.getId() + ":highestBid";
        String highestBidStr = redisTemplate.opsForValue().get(key);
        double highestBid = highestBidStr != null ? Double.parseDouble(highestBidStr) : item.getStartingPrice();

        if (amount <= highestBid) {
            return "Bid must be higher than current highest bid: " + highestBid;
        }

        // Save bid in DB
        Bid bid = new Bid();
        bid.setUser(user);
        bid.setItem(item);
        bid.setAmount(amount);
        bidRepository.save(bid);

        // Update Redis
        redisTemplate.opsForValue().set(key, String.valueOf(amount));

        return "Bid placed successfully! New highest bid: " + amount;
    }

    @GetMapping("/highest/{itemId}")
    public String getHighestBid(@PathVariable Long itemId) {
        String key = "item:" + itemId + ":highestBid";
        String bid = redisTemplate.opsForValue().get(key);
        return bid != null ? bid : "No bids yet";
    }
    @GetMapping
    public List<Bid> getAllBids() {
        return bidRepository.findAll();
    }

}
