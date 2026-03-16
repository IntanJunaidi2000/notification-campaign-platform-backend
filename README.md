# Notification Campaign Platform

A multi-tenant notification and campaign platform built with Java Spring Boot. 
Allows companies to send large-scale notifications (Email, SMS, Push) to their 
customers reliably with retry logic, rate limiting, and async processing.

## Tech Stack
- Java 21
- Spring Boot 3.x
- Spring Data JPA
- H2 Database (in-memory)
- Maven

## How to Run

1. Clone the repository
```bash
git clone https://github.com/IntanJunaidi2000/notification-campaign-platform-backend.git
cd notification-campaign-platform
```

2. Run the application
```bash
mvn spring-boot:run
```

3. The app starts at `http://localhost:8080`
4. H2 Console available at `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:campaigndb`
   - Username: `sa`
   - Password: (empty)

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/tenants | Create a new tenant |
| GET | /api/tenants | Get all tenants |
| POST | /api/campaigns | Create campaign with CSV upload |
| GET | /api/campaigns | Get all campaigns |
| GET | /api/campaigns/{id} | Get campaign by ID |
| POST | /api/campaigns/{id}/retry-failures | Retry failed notifications |

## Creating a Campaign (Postman)

1. Create a tenant:
   - POST `/api/tenants` with body: `{"name": "Maybank"}`

2. Create a CSV file with format:
```
recipientId,email,phone
R001,ali@email.com,0123456789
R002,siti@email.com,0134567890
R003,ahmad@email.com,0112345678
```

3. Create a campaign:
   - POST `/api/campaigns` with form-data:
     - tenantId: 1
     - name: February Bill Reminder
     - channel: EMAIL
     - messageTemplate: Your bill is due tomorrow
     - csvFile: (upload CSV file)

## Project Structure
```
src/main/java/com/appfuxion/campaign_platform/
├── entity/          # Data models (Tenant, Campaign, Recipient, etc.)
├── repository/      # Database access layer
├── service/         # Business logic (campaign processing, notifications)
├── controller/      # REST API endpoints
└── exception/       # Global error handling
```

## Testing Exponential Backoff

To test the retry mechanism with exponential backoff, use a larger CSV file 
to increase the chances of simulated provider failures.

1. Create a CSV file `test_large.csv`:
```
recipientId,email,phone
R001,ali@email.com,0123456789
R002,siti@email.com,0134567890
R003,ahmad@email.com,0112345678
R004,mei@email.com,0145678901
R005,kumar@email.com,0156789012
R006,sarah@email.com,0167890123
R007,james@email.com,0178901234
R008,lisa@email.com,0189012345
R009,raj@email.com,0190123456
R010,nina@email.com,0101234567
```

2. Create a campaign:
   - POST `/api/campaigns` with form-data using the large CSV

3. Check the console logs for:
```
Exponential backoff: waiting 2000ms before retry   ← 1st retry
Exponential backoff: waiting 4000ms before retry   ← 2nd retry
Exponential backoff: waiting 8000ms before retry   ← 3rd retry
```

4. Note: R002 will be automatically SKIPPED due to the Global Suppression List

5. To retry failed notifications manually:
   - POST `/api/campaigns/{id}/retry-failures`

## Features Implemented

- **Async Processing** — Campaign creation returns 202 immediately, notifications process in background
- **Streaming CSV** — Reads CSV line-by-line to handle large files without OutOfMemory errors
- **Retry with Exponential Backoff** — Failed notifications retry up to 3 times with increasing delays (2s, 4s, 8s)
- **Rate Limiting** — 100 requests per minute per channel
- **Idempotency** — Unique constraint on (campaign_id, recipient_id) prevents duplicate notifications
- **Global Suppression List** — Recipients who opted out are marked as SKIPPED
- **PII Data Masking** — Recipient data is masked in logs for GDPR/SOC2 compliance
- **Structured Logging** — All logs include tenantId, campaignId, jobId, and status
- **Global Exception Handling** — Clean error responses with proper HTTP status codes