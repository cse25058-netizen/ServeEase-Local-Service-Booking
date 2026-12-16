-- =============================================================================
-- ServeEase – Local Service Booking Platform
-- PostgreSQL Relational Schema (9 Normalized Tables)
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ENUM Types
CREATE TYPE user_role AS ENUM ('CUSTOMER', 'PROVIDER', 'ADMIN');
CREATE TYPE service_category AS ENUM ('ELECTRICIAN', 'PLUMBER', 'CLEANER', 'APPLIANCE');
CREATE TYPE approval_status AS ENUM ('PENDING', 'APPROVED', 'SUSPENDED');
CREATE TYPE booking_status AS ENUM (
  'REQUESTED',
  'ACCEPTED',
  'IN_PROGRESS',
  'COMPLETED',
  'REJECTED',
  'CANCELLED'
);
CREATE TYPE complaint_status AS ENUM ('OPEN', 'IN_REVIEW', 'RESOLVED');

-- 1. USERS
CREATE TABLE users (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name           VARCHAR(120) NOT NULL,
  email          VARCHAR(160) NOT NULL UNIQUE,
  password_hash  TEXT NOT NULL,
  role           user_role NOT NULL DEFAULT 'CUSTOMER',
  phone          VARCHAR(30),
  neighborhood   VARCHAR(120),
  is_active      BOOLEAN NOT NULL DEFAULT TRUE,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. PROVIDER PROFILES (1:1 with users)
CREATE TABLE provider_profiles (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id           UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
  business_name     VARCHAR(160) NOT NULL,
  category          service_category NOT NULL,
  bio               TEXT NOT NULL DEFAULT '',
  service_area      VARCHAR(160) NOT NULL,
  years_experience  INT NOT NULL DEFAULT 0 CHECK (years_experience >= 0),
  approval_status   approval_status NOT NULL DEFAULT 'PENDING',
  rating_avg        NUMERIC(2,1) NOT NULL DEFAULT 0.0,
  total_reviews     INT NOT NULL DEFAULT 0,
  completed_jobs    INT NOT NULL DEFAULT 0,
  verified_badge    BOOLEAN NOT NULL DEFAULT FALSE,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. SERVICES (1:N from provider_profiles)
CREATE TABLE services (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provider_id       UUID NOT NULL REFERENCES provider_profiles(id) ON DELETE CASCADE,
  category          service_category NOT NULL,
  title             VARCHAR(160) NOT NULL,
  description       TEXT NOT NULL,
  fixed_price       INT NOT NULL CHECK (fixed_price > 0),
  duration_minutes  INT NOT NULL CHECK (duration_minutes >= 15),
  is_available      BOOLEAN NOT NULL DEFAULT TRUE,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_services_category ON services(category);
CREATE INDEX idx_services_provider ON services(provider_id);

-- 4. AVAILABILITY SLOTS (fixed appointment windows, unique per provider/date/window)
CREATE TABLE availability_slots (
  id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provider_id           UUID NOT NULL REFERENCES provider_profiles(id) ON DELETE CASCADE,
  slot_date             DATE NOT NULL,
  time_window           VARCHAR(40) NOT NULL,
  is_booked             BOOLEAN NOT NULL DEFAULT FALSE,
  booked_by_booking_id  UUID NULL,
  CONSTRAINT uq_provider_date_window UNIQUE (provider_id, slot_date, time_window)
);

CREATE INDEX idx_slots_provider_date ON availability_slots(provider_id, slot_date);

-- 5. BOOKINGS (One service per booking, Pay After Service)
CREATE TABLE bookings (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code            VARCHAR(20) NOT NULL UNIQUE,
  customer_id     UUID NOT NULL REFERENCES users(id),
  provider_id     UUID NOT NULL REFERENCES provider_profiles(id),
  service_id      UUID NOT NULL REFERENCES services(id),
  slot_id         UUID NOT NULL REFERENCES availability_slots(id),
  address         TEXT NOT NULL,
  notes           TEXT NOT NULL DEFAULT '',
  total_price     INT NOT NULL CHECK (total_price > 0),
  payment_method  VARCHAR(40) NOT NULL DEFAULT 'Pay After Service',
  status          booking_status NOT NULL DEFAULT 'REQUESTED',
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- CRITICAL DB-LEVEL CONCURRENCY GUARD:
-- Prevents two overlapping ACCEPTED or IN_PROGRESS bookings on the exact same slot
-- even under simultaneous API acceptance requests.
CREATE UNIQUE INDEX uq_one_active_booking_per_slot
  ON bookings(slot_id)
  WHERE status IN ('ACCEPTED', 'IN_PROGRESS');

CREATE INDEX idx_bookings_customer ON bookings(customer_id);
CREATE INDEX idx_bookings_provider ON bookings(provider_id);
CREATE INDEX idx_bookings_status ON bookings(status);

-- 6. BOOKING STATUS HISTORY (Audit trail)
CREATE TABLE booking_status_history (
  id               BIGSERIAL PRIMARY KEY,
  booking_id       UUID NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
  from_status      VARCHAR(24) NOT NULL,
  to_status        VARCHAR(24) NOT NULL,
  changed_by_role  VARCHAR(24) NOT NULL,
  changed_by_id    UUID NULL REFERENCES users(id),
  note             TEXT NOT NULL DEFAULT '',
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_history_booking ON booking_status_history(booking_id);

-- 7. REVIEWS (Strictly ONE review per completed booking)
CREATE TABLE reviews (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  booking_id   UUID NOT NULL UNIQUE REFERENCES bookings(id) ON DELETE CASCADE,
  customer_id  UUID NOT NULL REFERENCES users(id),
  provider_id  UUID NOT NULL REFERENCES provider_profiles(id),
  rating       INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment      TEXT NOT NULL DEFAULT '',
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 8. NOTIFICATIONS
CREATE TABLE notifications (
  id                    BIGSERIAL PRIMARY KEY,
  recipient_user_id     UUID NULL REFERENCES users(id) ON DELETE CASCADE,
  recipient_role        VARCHAR(24) NOT NULL,
  title                 VARCHAR(160) NOT NULL,
  message               TEXT NOT NULL,
  related_booking_code  VARCHAR(20),
  is_read               BOOLEAN NOT NULL DEFAULT FALSE,
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_role ON notifications(recipient_role, is_read);

-- 9. COMPLAINTS
CREATE TABLE complaints (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  booking_id       UUID NOT NULL REFERENCES bookings(id),
  customer_id      UUID NOT NULL REFERENCES users(id),
  provider_id      UUID NOT NULL REFERENCES provider_profiles(id),
  subject          VARCHAR(160) NOT NULL,
  description      TEXT NOT NULL,
  status           complaint_status NOT NULL DEFAULT 'OPEN',
  resolution_note  TEXT NOT NULL DEFAULT '',
  resolved_by      UUID NULL REFERENCES users(id),
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
