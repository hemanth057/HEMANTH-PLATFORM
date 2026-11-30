# Fencing Stone Delivery — Spring Boot + MongoDB starter

This is the first working backend + mobile-friendly customer website for your own fencing-stone business.

## Included
- Customer website at `/`
- Stone categories (placeholder product names)
- Quotation request form
- MongoDB persistence for quotation requests
- Owner-only HTTP Basic authentication
- Owner dashboard at `/admin.html`
- Update quotation totals, status, lorry owner, vehicle number, driver phone and delivery notes
- Docker Compose for local MongoDB

## Requirements
- Java 17 or newer
- Maven 3.6+ (or use Maven Wrapper if you add one)
- Docker Desktop, or a local MongoDB server

## 1. Start MongoDB
From this project folder:
```bash
docker compose up -d
```
If Docker is not installed, install MongoDB locally and update `MONGODB_URI`.

## 2. Set owner credentials

Linux/macOS:
```bash
export OWNER_USERNAME=owner
export OWNER_PASSWORD='use-a-long-unique-password-here'
```

Windows PowerShell:
```powershell
$env:OWNER_USERNAME="owner"
$env:OWNER_PASSWORD="use-a-long-unique-password-here"
```

Do not use the sample password in production.

## 3. Start Spring Boot

Linux/macOS:
```bash
mvn spring-boot:run
```

Windows:
```powershell
mvn spring-boot:run
```

Open:
- Customer website: http://localhost:8080/
- Owner dashboard: http://localhost:8080/admin.html

The dashboard prompts for HTTP Basic credentials; use the environment variables above.

## 4. Test the API

Public products:
```bash
curl http://localhost:8080/api/products
```

Create quotation request:
```bash
curl -X POST http://localhost:8080/api/quotations \
  -H "Content-Type: application/json" \
  -d '{
    "customerName":"Demo Customer",
    "phone":"9000000000",
    "product":"Standard fencing stones",
    "quantity":300,
    "dimensions":"6 feet, confirm exact specification",
    "deliveryTown":"Nellore",
    "deliveryAddress":"Demo village, Nellore district",
    "transportPreference":"Recommend best available option",
    "notes":"Need unloading and placement help"
  }'
```

List requests (owner auth):
```bash
curl -u "owner:YOUR_PASSWORD" http://localhost:8080/api/admin/quotations
```

## Important limitations before real public launch
- The product catalogue is hard-coded placeholder data; add your real stone dimensions, stock and photos.
- No payment gateway, automatic WhatsApp/SMS, map routing, GPS tracking or separate driver login is included.
- This starter uses HTTP Basic for the owner dashboard. Before public deployment, use HTTPS, strengthen authentication and review CSRF/session strategy, add rate limiting, audit logs, backups and privacy/legal notices.
- Validate quotation totals and business rules server-side before treating them as final. This starter records values entered by the owner; it does not calculate transport rates.
- Add a customer-facing order reference/status lookup before promising online order tracking.
- Do not put production secrets in source control.
