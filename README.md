# Rule Engine — Full Stack Application
## Stack: Java 11 · Spring Boot 2.7 · Angular 12 · PostgreSQL

---

## Prerequisites
- Java 11+
- Maven 3.8+
- Node 14+ / npm 6+
- PostgreSQL 13+

---

## 1. Database Setup
```sql
CREATE DATABASE rule_engine_db;
CREATE USER rule_engine WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE rule_engine_db TO rule_engine;
```
Flyway will auto-run `V1__init_schema.sql` on first boot.

---

## 2. Backend Setup
```bash
cd backend
# Edit src/main/resources/application.yml — update DB credentials if needed
mvn clean install -DskipTests
mvn spring-boot:run
# API runs at http://localhost:8080/api
```

### Environment variables (optional)
| Variable | Default | Description |
|---|---|---|
| DB_USERNAME | postgres | PostgreSQL username |
| DB_PASSWORD | postgres | PostgreSQL password |
| JWT_SECRET | (built-in) | JWT signing secret (change in prod) |
| CORS_ORIGINS | http://localhost:4200 | Allowed frontend origins |

---

## API Documentation
After starting the backend, access Swagger UI at:
**http://localhost:8080/swagger-ui/index.html**

---

## 3. Frontend Setup
```bash
cd frontend
npm install
npm start
# UI runs at http://localhost:4200
```

### Production build
```bash
npm run build
# Output: dist/rule-engine-ui/  → deploy to Nginx / S3
```

---

## 4. Default Login
- Username: `admin`
- Password: `admin123`

---

## 5. API Reference

### Authentication
```
POST /api/auth/login
{ "username": "admin", "password": "admin123" }
→ { "token": "Bearer ..." }
```

### Evaluation (from your Java app)
```
POST /api/evaluate
Authorization: Bearer <token>
{
  "groupId": "550e8400-e29b-41d4-a716-446655440000",
  "groupName": "pricing-rules",  // optional - for reference only
  "facts": { "userType": "PREMIUM", "country": "IN", "age": 28 },
  "dryRun": false
}
→ {
    "matched": true,
    "matchedRuleId": "uuid...",
    "matchedRuleName": "Premium India Discount",
    "result": { "discount": "10%", "badge": "GOLD" },
    "evaluationTimeMs": 12,
    "trace": [...]
  }
```

**Important:** Always use `groupId` (UUID) for API calls to ensure proper multi-user isolation. 
Different users can create groups with the same name; `groupId` is the unique identifier across the system.

### Dry Run (test without logging)
```
POST /api/evaluate/dry-run
```

---

## 6. Project Structure
```
rule-engine/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/ruleengine/
│       ├── controller/       REST controllers
│       ├── service/          Business logic
│       ├── engine/           Easy Rules + condition evaluator
│       ├── entity/           JPA entities
│       ├── repository/       Spring Data JPA repos
│       ├── dto/              Request/Response DTOs
│       ├── config/           Security (JWT + CORS)
│       └── exception/        Global error handling
│
└── frontend/
    └── src/app/
        ├── core/             Guards, interceptors, services
        ├── shared/           Models, shared styles
        └── modules/
            ├── auth/         Login page
            ├── layout/       Sidebar shell
            ├── dashboard/    Stats overview
            ├── groups/       Group + Rule management
            └── evaluator/    Live rule testing
```

---

## 7. Integrating from another Java app
```java
// Add to pom.xml (or just use RestTemplate directly)
RestTemplate rest = new RestTemplate();

// Get the group ID from the Rule Engine UI (visible in evaluator panel)
String groupId = "550e8400-e29b-41d4-a716-446655440000";  // UUID of your rule group

Map<String, Object> request = Map.of(
    "groupId", groupId,  // Required: Use group ID for safety
    "groupName", "pricing-rules",  // Optional: Reference only
    "facts", Map.of("userType", "PREMIUM", "country", "IN", "age", 28)
);

HttpHeaders headers = new HttpHeaders();
headers.setBearerAuth("your-jwt-token");

ResponseEntity<Map> response = rest.exchange(
    "http://rule-engine-server/api/evaluate",
    HttpMethod.POST,
    new HttpEntity<>(request, headers),
    Map.class
);

Map<String, Object> result = (Map) ((Map) response.getBody()).get("data");
String discount = (String) result.get("result.discount");

// Find the group ID in Rule Engine UI:
// 1. Navigate to Rule Evaluator
// 2. Select your rule group from dropdown
// 3. The Group ID will be displayed in the blue info box below the dropdown
// 4. Click the copy button to copy to clipboard
```

---

## 9. User Isolation
This application implements **user-specific data isolation**. Each authenticated user:
- Can only view and manage their own rule groups and rules
- Sees only their evaluation logs and statistics
- Has rule group names unique within their account (not globally)
- Cannot access or modify other users' data

When integrating via API, ensure requests include proper JWT authentication to maintain isolation.

---
- ✅ **User Isolation**: Each user sees only their own rule groups, rules, and evaluation logs
- ✅ Visual rule builder — no code needed for business logic changes
- ✅ AND / OR / NOT condition trees
- ✅ Dynamic JSON output with `{{variable}}` substitution
- ✅ Multi-project support via rule groups (per user)
- ✅ Dry-run testing with full evaluation trace
- ✅ Audit log — every change tracked
- ✅ JWT authentication
- ✅ Priority-based rule firing (first-match or all-match)
- ✅ Toggle rules on/off without deployment
- ✅ Dark, professional UI
