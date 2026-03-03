package com.example.Backend.controllers;
import com.example.Backend.entity.Inventory;
import com.example.Backend.repository.InventoryRepository;
import com.example.Backend.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
public class FlashSaleController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // --- 1. INJECT THE MYSQL REPOSITORY ---
    @Autowired
    private InventoryRepository inventoryRepository;

    @PostMapping("/buy/{productId}")
    public ResponseEntity<String> buyProduct(
            @PathVariable Long productId,
            @RequestParam Long userId) {

        boolean isSuccess = inventoryService.placeOrderFast(productId, userId);

        if (isSuccess) {
            return ResponseEntity.ok("Success! You are in line.");
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Sorry, sold out!");
        }
    }

    // --- 2. UPGRADE THE ADMIN ENDPOINT ---
    // --- 2. THE SMART ADMIN BACKDOOR ---
    @GetMapping("/admin/restock")
    public String restockDatabase() {

        // Step A: Safely Seed the MySQL Database
        // 1. Try to find the existing product in the DB
        Inventory iphone = inventoryRepository.findById(1L)
                .orElse(new Inventory(1L, "iPhone 15 Pro", 0)); // 2. If it doesn't exist, create it

        // 3. Set the stock back to 50. (Notice we do NOT touch the version number!)
        iphone.setStockCount(50);

        // 4. Save it. Hibernate will automatically increment the existing version safely.
        inventoryRepository.save(iphone);

        // Step B: Seed the Redis Cache
        redisTemplate.opsForValue().set("item_1", "50");

        return "SUCCESS: Both MySQL and Redis are fully restocked with 50 iPhones!";
    }
}