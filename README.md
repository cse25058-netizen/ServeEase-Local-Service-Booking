# ServeEase – Local Service Booking Platform

Complete full-stack deliverable containing:
1. **Android Frontend App (`/app`)** — Kotlin, Jetpack Compose, Material 3, Room SQLite (with pre-seeded demo data, conflict-safe slot locking, role switcher for Customer/Provider/Admin, and an interactive 8-section **Project Planning Report** with labelled Architecture, ER, and Workflow diagrams).
2. **Backend REST API Server (`/backend`)** — Node.js, Express.js, PostgreSQL, bcrypt + JWT Authentication, RBAC middleware, atomic `SELECT ... FOR UPDATE` booking conflict guard, and Postman collection.

---

## Project Structure

```text
ServeEase/
├── app/                                      # Android Frontend (Kotlin + Jetpack Compose + Room)
│   └── src/main/java/com/example/
│       ├── data/                             # Room entities, DAO, DB, seed data, repository + Retrofit API interface
│       └── ui/
│           ├── screens/                      # Explore, Bookings, Dashboard, PlanningReport + Diagrams
│           └── theme/                        # ServeEase palette, typography, shapes
├── backend/                                  # Node.js + Express.js + PostgreSQL API Server
│   ├── schema.sql                            # 9 normalized tables + UNIQUE partial index conflict guard
│   ├── seed.sql                              # Sample users, providers, services, slots
│   ├── .env.example                          # Environment variables template
│   ├── postman/ServeEase_API.postman_collection.json
│   ├── tests/lifecycle.test.js               # Node test suite for RBAC & conflict prevention
│   └── src/
│       ├── server.js                         # Express entry point
│       ├── db.js                             # PostgreSQL Pool
│       ├── middleware/auth.js                # JWT + RBAC guards
│       └── routes/                           # auth.js, services.js, bookings.js, admin.js
└── README.md
```

---

## Backend Setup (`Node.js + Express + PostgreSQL`)

```bash
cd backend
cp .env.example .env
# Update DATABASE_URL and JWT_SECRET inside .env

# 1. Create database & load schema + seed data
createdb serveease
psql "$DATABASE_URL" -f schema.sql
psql "$DATABASE_URL" -f seed.sql

# 2. Install dependencies & run server
npm install
npm run dev   # starts on http://localhost:4000

# 3. Run automated lifecycle & conflict-guard tests
npm test
```

Import `backend/postman/ServeEase_API.postman_collection.json` into Postman to test all endpoints.

---

## Key API Endpoints

| Method | Endpoint | Auth / Role | Purpose |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | Public | Server health check |
| `POST` | `/api/auth/register` | Public | Register Customer/Provider with bcrypt |
| `POST` | `/api/auth/login` | Public | Verify password & issue JWT |
| `GET` | `/api/services?category&q&page` | Public | Search, filter & paginate approved services |
| `POST` | `/api/services` | `PROVIDER` | Create fixed-price service |
| `GET` | `/api/bookings` | Authenticated | Role-scoped bookings list |
| `POST` | `/api/bookings` | `CUSTOMER` | Create fixed-slot booking (`Pay After Service`) |
| `PATCH` | `/api/bookings/:id/accept` | `PROVIDER` / `ADMIN` | Atomic slot lock + auto-reject competing requests |
| `PATCH` | `/api/bookings/:id/status` | Role-enforced | Strict state machine transition |
| `POST` | `/api/bookings/:id/review` | `CUSTOMER` (Owner) | Strictly 1 review per `COMPLETED` booking |
| `PATCH` | `/api/admin/providers/:id/approval` | `ADMIN` | Approve or suspend provider |
| `PATCH` | `/api/admin/complaints/:id/resolve` | `ADMIN` | Resolve customer complaint |

---

## Conflict Prevention Guarantee

Overlap prevention is enforced at **two layers**:
1. **Application Transaction Layer**: `BEGIN` → `SELECT ... FOR UPDATE` on slot row → mark `is_booked = TRUE` → auto-reject competing `REQUESTED` bookings → `COMMIT`.
2. **PostgreSQL Index Layer**:
   ```sql
   CREATE UNIQUE INDEX uq_one_active_booking_per_slot
     ON bookings(slot_id)
     WHERE status IN ('ACCEPTED', 'IN_PROGRESS');
   ```
This guarantees zero double-bookings even under simultaneous acceptance requests.
