package com.example.Backend.workers;
import com.example.Backend.entity.Order;
import com.example.Backend.entity.Inventory;
import com.example.Backend.repository.InventoryRepository;
import com.example.Backend.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderWorker {

    // 1. Initialize the Logger
    private static final Logger logger = LoggerFactory.getLogger(OrderWorker.class);

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private OrderRepository orderRepository;

    @RabbitListener(queues = "flash_sale_orders")
    @Transactional
    public void processOrder(String message) {
        try {
            String[] parts = message.split(",");
            Long productId = Long.parseLong(parts[0]);
            Long userId = Long.parseLong(parts[1]);

            Inventory inventory = inventoryRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found!"));

            inventory.setStockCount(inventory.getStockCount() - 1);
            inventoryRepository.save(inventory);

            Order newOrder = new Order(productId, userId, "COMPLETED");
            orderRepository.save(newOrder);

            // 2. Use logger.info instead of System.out.println
            logger.info("Worker successfully saved order to MySQL for User: {}", userId);

        } catch (Exception e) {
            // 3. Use logger.error instead of e.printStackTrace()
            logger.error("Worker failed to process message: {}", message, e);
        }
    }
}