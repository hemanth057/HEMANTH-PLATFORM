# HEMANTH PLATFORM

A multi-service web application that brings marketplace, shopping and booking workflows together in one platform. The repository contains Spring Boot services, browser-based interfaces and deployment configuration.

## Project overview

The platform is organised around independently structured backend services:

| Service | Responsibility |
|---|---|
| Auth Service | Customer registration, login and JWT authentication |
| API Gateway | Entry point and routing for backend APIs |
| Eureka Server | Service registration and discovery |
| Product Service | Product catalogue, marketplace APIs and static web pages |
| Order Service | Order and booking-related APIs |
| Payment Service | Demo payment workflows and Razorpay integration code |
| Notification Service | Kafka event consumption and optional email notifications |

The repository also contains a separate **Fencing Stone Delivery** Spring Boot application for quotation requests and owner-side quotation management.

## Main application features

- Customer registration and login
- Product catalogue and marketplace pages
- Cart, customer account and seller-related pages
- Order-related workflows
- Bus booking and seat-selection pages
- Movie catalogue and show-booking modules
- Payment-related APIs, including demo payment flows
- Kafka-based notification event handling
- Separate fencing-stone quotation request website

Feature availability depends on the corresponding service and its configuration. Some modules are present in the source code but may not be deployed or connected end to end in the hosted environment.

## Technology stack

**Backend:** Java, Spring Boot, Spring Security, Spring Cloud Gateway, Netflix Eureka, REST APIs

**Data and messaging:** MongoDB, Apache Kafka, optional Redis configuration

**Payment and notifications:** Razorpay integration code, SMTP email support

**Frontend:** HTML, CSS, JavaScript

**Build and deployment:** Maven, Docker, Docker Compose, Render

## Architecture

```text
Customer Browser
      |
      v
Web pages / API Gateway
      |
      +---- Auth Service
      |
      +---- Product Service
      |
      +---- Order Service
      |
      +---- Payment Service
      |
      +---- Notification Service
                ^
                |
             Kafka events

Eureka Server supports service discovery for configured clients.
MongoDB is used by the data-backed services.
```

The diagram is a logical overview; exact routes and service-to-service calls depend on each service's configuration.

## Repository structure

```text
HEMANTH-PLATFORM/
├── websiteauthservice/
├── websiteapigateway/
├── websiteeurekaserver/
├── websiteproductservice/
├── websiteorderservice/
├── websitepaymentservice/
├── websitenotificationservice/
├── website-stone-delivery/
├── render.yaml
└── render-*.yaml
```

## Hosted preview

Customer sign-in page:

https://websiteproductservice.onrender.com/customer-auth.html

The project has Render deployment configuration. The services use the Render Free plan, so inactive services may sleep and take time to start on the first request. Check each service's deployment status before relying on a workflow.

## Running locally

Each Spring Boot service has its own Maven project and configuration. In general:

1. Install Java 17 and Maven.
2. Configure the required environment variables for the service you want to run.
3. Start required dependencies such as MongoDB and Kafka.
4. Start the Eureka Server if the selected services use service discovery.
5. Run the required service from its own directory:

```bash
mvn spring-boot:run
```

Do not commit real passwords, database connection strings, JWT secrets, SMTP credentials or payment-provider keys. Use environment variables or a local, untracked environment file.

## Important configuration notes

- The Payment Service contains demo-payment endpoints. A demo confirmation is simulated and does not charge real money.
- Razorpay-related code is present, but a live payment flow requires valid provider credentials, webhook configuration and end-to-end testing.
- Email notifications are configurable and may be disabled or run in test mode.
- Render Free services can have cold starts. A successful code build does not by itself prove that all services and user journeys work together.
- The separate Fencing Stone Delivery application README documents its own limitations and setup.

## Next improvements

- Add automated unit and integration tests for each service.
- Add a repeatable end-to-end test for registration, login, browsing, booking and order flows.
- Add a clear API reference and sample environment file with placeholder values only.
- Add screenshots or a short demo video.
- Verify payment webhooks, authorization rules and notification delivery in a test environment.
- Add centralized logging, request IDs and service health monitoring.
- Document which services are deployed and which features are demo-only.

## Author

**Hemanth Kumar B**

GitHub: https://github.com/hemanth057
