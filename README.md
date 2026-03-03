## 💻 Tech Stack

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2CA5E0?style=for-the-badge&logo=docker&logoColor=white)
![Redis](https://img.shields.io/badge/redis-%23DD0031.svg?style=for-the-badge&logo=redis&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/Rabbitmq-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![Apache JMeter](https://img.shields.io/badge/Apache_JMeter-D22128?style=for-the-badge&logo=apachejmeter&logoColor=white)
# High-Concurrency Flash Sale Engine 🚀

An enterprise-grade, event-driven Spring Boot backend engineered to process massive e-commerce traffic spikes (e.g., Black Friday sales, Ticketmaster drops) without database race conditions, system crashes, or inventory overselling.

## ⚠️ The Problem (The "Race Condition")
In standard synchronous CRUD applications, a sudden influx of concurrent users (e.g., 10,000+ users clicking "Buy" at the exact same millisecond) causes severe database bottlenecks. Concurrent read/writes lead to **row-level locking**, connection pool exhaustion, and the critical business failure of **overselling** (accepting more orders than physical stock available).

## 🧠 The Architecture & Solution
To achieve sub-millisecond inventory validation and 100% data integrity, this system decouples the transaction process into a **Three-Tiered Event-Driven Architecture**:

1. **The Fast Path (Redis + Lua):** Instead of hitting the slow relational database, incoming requests execute an atomic Lua script in a Redis cache. Redis acts as a single-threaded gatekeeper, ensuring inventory is checked and decremented instantly and safely without race conditions.
2. **The Buffer (RabbitMQ):** Once Redis validates the stock, the order payload is pushed into a RabbitMQ message queue. The HTTP request is immediately terminated with a `200 OK`, keeping the REST Controller thin and latency extremely low.
3. **Eventual Consistency (MySQL):** A background `@RabbitListener` worker pulls messages from the queue at a controlled pace, safely persisting the permanent `Order` records and updating the MySQL physical stock using **Optimistic Locking (`@Version`)** as a secondary failsafe.

## 📊 Load Testing Results
To validate the architecture's resilience, the API was subjected to an extreme load test using Apache JMeter, simulating a massive traffic spike on limited local hardware.

**Test Parameters:**
* **Available Inventory:** 100 units
* **Concurrent Users:** 60,000
* **Ramp-up Period:** 1 second

**Results & System Behavior:**
* **100** requests successfully secured an item, were pushed to the RabbitMQ queue, and saved to the database.
* **59,900** requests were safely rejected by the Redis gatekeeper with an HTTP 409 (Sold Out) status.
* **0 Data Anomalies:** The MySQL `orders` table contained exactly 100 rows, proving 0 overselling despite 60,000 concurrent requests fighting for the same rows.
* **100% System Uptime:** The decoupled architecture prevented the Tomcat server and MySQL database from crashing under load.


## ⚙️ How to Run Locally

1. **Start the Infrastructure:**
   Ensure Docker Desktop is running, then spin up the MySQL, Redis, and RabbitMQ containers:
   ```bash
   docker-compose up -d

Start the Application:
Run the Spring Boot application via your IDE or Maven.

Restock the Inventory:
Hit the admin backdoor endpoint in your browser to seed MySQL and Redis with 100 items:
http://localhost:8080/api/sales/admin/restock

Run the Attack:
Open the included .jmx file in Apache JMeter and hit start.
