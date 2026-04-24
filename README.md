# Quiz Leaderboard System - Bajaj Finserv Qualifier

## Overview
This is a Spring Boot backend application built to consume, process, and aggregate data from a simulated distributed quiz system. It demonstrates robust handling of asynchronous API polling, data deduplication, and score aggregation.

## Core Technical Implementations
* **Automated Polling Mechanism:** Executes exactly 10 sequential `GET` requests to the validator API to retrieve complete event data.
* **Rate Limiting:** Implements a strict, mandatory 5-second delay between network calls to adhere to API constraints.
* **Idempotency & Deduplication:** Simulates real-world distributed system handling by identifying and discarding duplicate payload deliveries. This is achieved using a highly efficient Java `HashSet` that filters unique events based on a composite key (`roundId + participant`).
* **Data Aggregation & Sorting:** Utilizes a `HashMap` to maintain running totals per participant in memory, which is then streamed, sorted in descending order, and mapped into Data Transfer Objects (DTOs) for the final submission payload.

## Tech Stack
* **Language:** Java 21
* **Framework:** Spring Boot 3.x
* **HTTP Client:** Spring RestTemplate

## How to Run Locally
1. Clone the repository: `git clone https://github.com/your-username/quiz-leaderboard-system.git`
2. Navigate into the directory: `cd quiz-leaderboard-system`
3. Execute the Maven wrapper:
   * **Mac/Linux:** `./mvnw spring-boot:run`
   * **Windows:** `.\mvnw spring-boot:run`