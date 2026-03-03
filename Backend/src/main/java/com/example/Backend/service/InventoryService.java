package com.example.Backend.service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class InventoryService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DefaultRedisScript<Long> stockScript;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // The Queue Name
    private static final String ORDER_QUEUE = "flash_sale_orders";

    public boolean placeOrderFast(Long productId, Long userId) {
        String redisKey = "item_" + productId;

        // 1. Execute the Atomic Lua Script
        Long result = redisTemplate.execute(stockScript, Collections.singletonList(redisKey));

        if (result != null && result == 1L) {
            // 2. Success! The user secured the item in Redis.
            // Now, push the order to RabbitMQ for background processing.
            String orderMessage = productId + "," + userId;
            rabbitTemplate.convertAndSend(ORDER_QUEUE, orderMessage);

            System.out.println("User " + userId + " secured item! Sent to queue.");
            return true;
        }

        // 3. Sold Out!
        System.out.println("User " + userId + " failed to buy. Sold out!");
        return false;
    }
}