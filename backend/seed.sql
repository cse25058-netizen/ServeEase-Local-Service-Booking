-- =============================================================================
-- ServeEase Seed Data (PostgreSQL)
-- Default demo password for all seeded accounts (hashed via bcrypt in real env):
-- "ServeEase@123"
-- =============================================================================

INSERT INTO users (id, name, email, password_hash, role, phone, neighborhood) VALUES
  ('11111111-1111-1111-1111-111111111101', 'Aarav Mehta', 'aarav.mehta@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', '+1 555-0142', 'Downtown North'),
  ('11111111-1111-1111-1111-111111111102', 'Maya Patel', 'maya.patel@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', '+1 555-0188', 'Oakridge Hills'),
  ('22222222-2222-2222-2222-222222222201', 'Daniel Brooks', 'daniel@voltcraft.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PROVIDER', '+1 555-0211', 'Downtown & Midtown'),
  ('22222222-2222-2222-2222-222222222202', 'Priya Nair', 'priya@flowfix.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PROVIDER', '+1 555-0244', 'Oakridge & Westside'),
  ('22222222-2222-2222-2222-222222222203', 'Sofia Morales', 'sofia@sparklehome.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PROVIDER', '+1 555-0277', 'Citywide'),
  ('22222222-2222-2222-2222-222222222204', 'Kenji Takahashi', 'kenji@appliancemed.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PROVIDER', '+1 555-0299', 'Midtown & Eastpark'),
  ('22222222-2222-2222-2222-222222222205', 'Marcus Grant', 'marcus@brightwire.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PROVIDER', '+1 555-0315', 'Southbay'),
  ('99999999-9999-9999-9999-999999999901', 'Elena Vance', 'admin@serveease.example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', '+1 555-0100', 'HQ Operations')
ON CONFLICT (email) DO NOTHING;

INSERT INTO provider_profiles (id, user_id, business_name, category, bio, service_area, years_experience, approval_status, rating_avg, total_reviews, completed_jobs, verified_badge) VALUES
  ('33333333-3333-3333-3333-333333333301', '22222222-2222-2222-2222-222222222201', 'VoltCraft Electrical', 'ELECTRICIAN', 'Licensed residential electrician specializing in circuit diagnostics and smart lighting.', 'Downtown & Midtown', 9, 'APPROVED', 4.9, 2, 184, TRUE),
  ('33333333-3333-3333-3333-333333333302', '22222222-2222-2222-2222-222222222202', 'FlowFix Plumbing Co.', 'PLUMBER', 'Fast leak detection, kitchen & bath fixture repairs, and drain clearing.', 'Oakridge & Westside', 7, 'APPROVED', 4.8, 1, 142, TRUE),
  ('33333333-3333-3333-3333-333333333303', '22222222-2222-2222-2222-222222222203', 'SparkleHome Cleaners', 'CLEANER', 'Eco-friendly deep cleaning teams for homes and apartments.', 'Citywide', 6, 'APPROVED', 4.7, 1, 260, TRUE),
  ('33333333-3333-3333-3333-333333333304', '22222222-2222-2222-2222-222222222204', 'ApplianceMed Tech', 'APPLIANCE', 'Certified technician for washers, refrigerators, and AC servicing.', 'Midtown & Eastpark', 11, 'APPROVED', 4.9, 1, 198, TRUE),
  ('33333333-3333-3333-3333-333333333305', '22222222-2222-2222-2222-222222222205', 'BrightWire Pros', 'ELECTRICIAN', 'New applicant awaiting admin verification.', 'Southbay', 4, 'PENDING', 0.0, 0, 0, FALSE)
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO services (id, provider_id, category, title, description, fixed_price, duration_minutes) VALUES
  ('44444444-4444-4444-4444-444444444401', '33333333-3333-3333-3333-333333333301', 'ELECTRICIAN', 'Circuit Breaker & Safety Check', 'Full panel inspection and load balancing report.', 75, 60),
  ('44444444-4444-4444-4444-444444444402', '33333333-3333-3333-3333-333333333301', 'ELECTRICIAN', 'Smart Switch & Lighting Setup', 'Install up to 4 smart dimmers with app pairing.', 95, 90),
  ('44444444-4444-4444-4444-444444444403', '33333333-3333-3333-3333-333333333302', 'PLUMBER', 'Kitchen Sink & Pipe Leak Repair', 'Diagnose and seal under-sink leaks and valves.', 65, 60),
  ('44444444-4444-4444-4444-444444444404', '33333333-3333-3333-3333-333333333303', 'CLEANER', 'Deep Home Cleaning (2 BHK)', 'Complete kitchen, bath, and floor deep clean.', 110, 150),
  ('44444444-4444-4444-4444-444444444405', '33333333-3333-3333-3333-333333333304', 'APPLIANCE', 'AC Tune-Up & Filter Servicing', 'Coil cleaning, drainage flush, and coolant check.', 80, 75)
ON CONFLICT DO NOTHING;

INSERT INTO availability_slots (id, provider_id, slot_date, time_window, is_booked) VALUES
  ('55555555-5555-5555-5555-555555555501', '33333333-3333-3333-3333-333333333301', '2026-12-18', '09:00 AM - 11:00 AM', FALSE),
  ('55555555-5555-5555-5555-555555555502', '33333333-3333-3333-3333-333333333301', '2026-12-18', '12:00 PM - 02:00 PM', FALSE),
  ('55555555-5555-5555-5555-555555555503', '33333333-3333-3333-3333-333333333302', '2026-12-18', '10:00 AM - 12:00 PM', FALSE),
  ('55555555-5555-5555-5555-555555555504', '33333333-3333-3333-3333-333333333303', '2026-12-19', '08:30 AM - 11:00 AM', FALSE),
  ('55555555-5555-5555-5555-555555555505', '33333333-3333-3333-3333-333333333304', '2026-12-19', '02:00 PM - 04:00 PM', FALSE)
ON CONFLICT DO NOTHING;
