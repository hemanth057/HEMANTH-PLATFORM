# HEMANTH ONE: Microservices Marketplace Platform

A multi-service web platform built with **Spring Boot microservices**. It covers marketplace and shopping pages, order and payment workflows, and event-based notifications, and it is deployed live on Render.

**Live demo:** https://websiteproductservice.onrender.com/marketplace.html
*(Hosted on Render's free tier. The first load can take up to a minute while the services wake up.)*

## Features
- Customer registration and login with JWT authentication
- Product catalogue and marketplace pages
- Cart, customer account, and seller pages
- Order workflows
- Payment APIs with a demo payment flow (Razorpay integration code)
- Kafka-based notification events, with optional email notifications

## Architecture

```mermaid
flowchart LR
    U[Customer Browser] --> G[API Gateway]
    G --> A[Auth Service]
    G --> P[Product Service]
    G --> O[Order Service]
    G --> Pay[Payment Service]
    K[(Apache Kafka)] --> N[Notification Service]
    A -. registers .-> E[Eureka Server]
    P -. registers .-> E
    O -. registers .-> E
    Pay -. registers .-> E
    N -. registers .-> E
    G -. discovers services .-> E
```

| Service | Folder | Responsibility |
|---|---|---|
| Auth Service | `websiteauthservice` | Customer registration, login, and JWT authentication |
| API Gateway | `websiteapigateway` | Entry point and routing for backend APIs |
| Eureka Server | `websiteeurekaserver` | Service registration and discovery |
| Product Service | `websiteproductservice` | Product catalogue, marketplace APIs, and static web pages |
| Order Service | `websiteorderservice` | Order-related workflows |
| Payment Service | `websitepaymentservice` | Demo payment workflows and Razorpay integration code |
| Notification Service | `websitenotificationservice` | Kafka event consumption and optional email notifications |

## Other Modules in This Repository
These are in the source code but are not part of the live demo: bus booking and seat selection, movie catalogue and show booking, and a separate Fencing Stone Delivery application for quotation requests.

## Tech Stack
- **Backend:** Java, Spring Boot, Spring Security, Spring Cloud Gateway, Netflix Eureka, REST APIs
- **Data and messaging:** MongoDB, Apache Kafka
- **Payments and notifications:** Razorpay integration code, SMTP email support
- **Build and deployment:** Maven, Docker, Docker Compose, Render (one config file per service: `render*.yaml`)
- **Version control:** Git and GitHub (209 commits)

## Run Locally
1. Install Java and Maven, and start MongoDB and Kafka (for example with Docker Compose).
2. Start `websiteeurekaserver` first, then the other services, and `websiteapigateway` last.
3. In each service folder, run:
   ```bash
   mvn spring-boot:run
   ```
4. Open the web pages served by the Product Service, or call the APIs through the gateway.

## Author
**Battula Hemanth Kumar**: [GitHub](https://github.com/hemanth057) | [LinkedIn](https://linkedin.com/in/battula-hemanth-kumar-864132353)
