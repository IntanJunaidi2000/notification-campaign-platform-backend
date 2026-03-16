# Engineering Notes

## 1. Architecture Decisions and Tradeoffs

### Three-Layer Architecture
The application follows Controller → Service → Repository pattern, separating 
concerns for maintainability and testability. Each layer has a single 
responsibility aligned with SOLID principles.

### Entity Design
- Used enums (Channel, CampaignStatus, NotificationStatus, TenantStatus) instead 
  of strings for type safety and extensibility
- Rich Domain Model: business logic like `canRetry()` lives inside the entity, 
  not just in services. The `setStatus()` method auto-updates the `updatedAt` 
  timestamp, ensuring consistency without relying on the service layer.
- Unique constraint on (campaign_id, recipient_id) in NotificationJob ensures 
  idempotency at the database level — no duplicate notifications even after 
  crashes and reprocessing

### Strategy Pattern for Channels
The notification system supports EMAIL, SMS, and PUSH channels via the Channel 
enum. The design allows easy extension to new channels without modifying existing 
code (Open/Closed Principle).

### Async Processing
Campaign creation returns 202 ACCEPTED immediately while notification processing 
runs in a background thread using Spring @Async. This prevents API timeouts for 
large campaigns with thousands of recipients.

### Tradeoffs
- Used H2 in-memory database for simplicity and portability — anyone can clone 
  and run without database setup. In production, would switch to PostgreSQL or MySQL.
- Simple counter-based rate limiting instead of Token Bucket algorithm. Works 
  for single-instance deployment but would need Redis-based limiting for 
  multi-instance.
- Simulated providers with random delays/failures instead of real integrations, 
  as specified in requirements.
- Hardcoded suppression list instead of database-backed. In production, this 
  would be a separate table with per-channel opt-out tracking.

## 2. How the System Scales

- **CSV Streaming**: BufferedReader reads CSV line-by-line, preventing 
  OutOfMemoryError for large files (e.g., 2 million recipients). The entire 
  file is never loaded into memory.
- **Async Processing**: @Async runs notification sending in background threads, 
  keeping API responsive. The client receives 202 ACCEPTED immediately.
- **Rate Limiting**: 100 requests/minute per channel prevents provider overload. 
  When the limit is reached, the system waits until the window resets.
- **Exponential Backoff**: Failed notifications wait progressively longer before 
  retrying (2s, 4s, 8s), preventing retry storms that could overwhelm providers.
- **For production scaling**: Would add message queue (RabbitMQ/Kafka) for 
  distributed processing across multiple worker instances, and Redis for 
  distributed rate limiting and coordination.

## 3. Failure Scenarios Considered

- **Provider failures**: 15-25% simulated failure rate with automatic retry 
  (max 3 attempts with exponential backoff)
- **Idempotency**: Unique constraint on (campaign_id, recipient_id) prevents 
  duplicate notifications even after system crashes and reprocessing
- **Retry strategy**: Failed jobs are set back to PENDING status after exponential 
  backoff delay. After max retries (3), the job stays FAILED permanently.
- **Manual retry**: The `/retry-failures` endpoint allows operators to manually 
  trigger reprocessing of all failed jobs for a campaign
- **Error tracking**: Every delivery attempt is logged in the DeliveryAttempt 
  table with error messages, attempt number, and response time for debugging
- **Global exception handling**: All errors return consistent JSON responses with 
  proper HTTP status codes (400, 404, 500) instead of raw stack traces

## 4. Business Rules Implemented

- **Global Suppression List**: Before creating a NotificationJob, the system 
  checks if the recipient has opted out. Suppressed recipients are marked as 
  SKIPPED (not FAILED), preserving accurate delivery metrics.
- **PII Data Masking**: All personally identifiable information (recipient IDs, 
  emails, phone numbers) is masked in application logs for GDPR/SOC2 compliance. 
  Short values are fully masked as "***", longer values show only the first 2 
  and last 3 characters (e.g., "ali@email.com" becomes "al***com").
- **Input Validation**: All API inputs are validated using Bean Validation 
  (@NotBlank, @NotNull). CSV files are checked for emptiness before processing. 
  Missing or invalid parameters return descriptive 400 error messages.

## 5. Known Limitations

- Single-threaded notification processing (no parallel workers)
- Rate limiting is per-application-instance, not distributed
- No authentication/authorization on API endpoints
- H2 in-memory database loses data on restart
- Suppression list is hardcoded, not database-backed
- No scheduled campaign support (scheduledTime field exists but processing 
  is not implemented)
- No exponential backoff delay on the manual retry-failures endpoint 
  (retries process immediately in sequence)
- Campaign counts (sentCount/failedCount) may briefly show stale data 
  during async processing

## 6. What Would Change in Production

- **Database**: Switch to PostgreSQL with Flyway for version-controlled schema 
  migrations
- **Message Queue**: Add RabbitMQ or Kafka for distributed async processing 
  across multiple worker instances
- **Authentication**: Add Spring Security with JWT or OAuth2 for API protection
- **Rate Limiting**: Use Redis with Token Bucket algorithm (Bucket4j or 
  Resilience4j) for distributed rate limiting
- **Circuit Breaker**: Add Resilience4j to automatically stop requests to 
  failing providers and prevent cascading failures
- **Suppression List**: Move to a database table with per-channel opt-out 
  tracking and an admin API for management
- **Monitoring**: Add Spring Actuator + Prometheus + Grafana for real-time 
  metrics dashboards
- **Containerization**: Dockerize application with docker-compose for 
  consistent deployment
- **CI/CD**: GitHub Actions pipeline for automated build, test, lint, and deploy
- **Testing**: Add JUnit unit tests for core logic (rate limiting, retries, 
  suppression) and integration tests with Testcontainers

## 7. AI Assistance

AI tools (Claude) were used to assist with:
- Boilerplate code generation for entities, repositories, and controllers
- Understanding new concepts like async processing, rate limiting, and 
  exponential backoff
- Code structure planning and architecture decisions
- Debugging compilation and runtime errors

All architecture decisions, integration, testing, and debugging were performed 
manually. Every line of generated code was reviewed and understood before 
inclusion. The overall system design, entity relationships, and business rule 
implementation were driven by my understanding of the requirements document.