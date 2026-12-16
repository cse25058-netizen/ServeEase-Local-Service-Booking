const express = require('express');
const { pool } = require('../db');
const { authenticate, requireRole } = require('../middleware/auth');

const router = express.Router();

const ALLOWED_TRANSITIONS = {
  REQUESTED: {
    PROVIDER: ['ACCEPTED', 'REJECTED'],
    CUSTOMER: ['CANCELLED'],
    ADMIN: ['ACCEPTED', 'REJECTED', 'CANCELLED'],
  },
  ACCEPTED: {
    PROVIDER: ['IN_PROGRESS', 'CANCELLED'],
    CUSTOMER: ['CANCELLED'],
    ADMIN: ['IN_PROGRESS', 'CANCELLED'],
  },
  IN_PROGRESS: {
    PROVIDER: ['COMPLETED'],
    CUSTOMER: [],
    ADMIN: ['COMPLETED'],
  },
  COMPLETED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
  REJECTED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
  CANCELLED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
};

// GET /api/bookings (scoped by role)
router.get('/', authenticate, async (req, res, next) => {
  try {
    let query;
    let params = [];
    if (req.user.role === 'CUSTOMER') {
      query = `SELECT b.*, s.title AS service_title, p.business_name AS provider_name,
                      sl.slot_date, sl.time_window
               FROM bookings b
               JOIN services s ON s.id = b.service_id
               JOIN provider_profiles p ON p.id = b.provider_id
               JOIN availability_slots sl ON sl.id = b.slot_id
               WHERE b.customer_id = $1
               ORDER BY b.updated_at DESC`;
      params = [req.user.id];
    } else if (req.user.role === 'PROVIDER') {
      query = `SELECT b.*, s.title AS service_title, u.name AS customer_name,
                      sl.slot_date, sl.time_window
               FROM bookings b
               JOIN services s ON s.id = b.service_id
               JOIN users u ON u.id = b.customer_id
               JOIN provider_profiles p ON p.id = b.provider_id
               JOIN availability_slots sl ON sl.id = b.slot_id
               WHERE p.user_id = $1
               ORDER BY b.updated_at DESC`;
      params = [req.user.id];
    } else {
      query = `SELECT b.*, s.title AS service_title, u.name AS customer_name,
                      p.business_name AS provider_name, sl.slot_date, sl.time_window
               FROM bookings b
               JOIN services s ON s.id = b.service_id
               JOIN users u ON u.id = b.customer_id
               JOIN provider_profiles p ON p.id = b.provider_id
               JOIN availability_slots sl ON sl.id = b.slot_id
               ORDER BY b.updated_at DESC`;
    }
    const { rows } = await pool.query(query, params);
    return res.json({ data: rows });
  } catch (err) {
    return next(err);
  }
});

// POST /api/bookings (Customer creates fixed-slot booking)
router.post('/', authenticate, requireRole('CUSTOMER'), async (req, res, next) => {
  const client = await pool.connect();
  try {
    const { service_id, slot_id, address, notes = '' } = req.body;
    if (!service_id || !slot_id || !address || !address.trim()) {
      return res.status(400).json({ error: 'service_id, slot_id, and address are required.' });
    }

    await client.query('BEGIN');
    const slotRes = await client.query('SELECT * FROM availability_slots WHERE id = $1 FOR UPDATE', [slot_id]);
    const slot = slotRes.rows[0];
    if (!slot) {
      await client.query('ROLLBACK');
      return res.status(404).json({ error: 'Slot not found.' });
    }
    if (slot.is_booked) {
      await client.query('ROLLBACK');
      return res.status(409).json({ error: 'Selected time slot is already booked.' });
    }

    const svcRes = await client.query('SELECT * FROM services WHERE id = $1 AND is_available = TRUE', [service_id]);
    const service = svcRes.rows[0];
    if (!service || service.provider_id !== slot.provider_id) {
      await client.query('ROLLBACK');
      return res.status(400).json({ error: 'Service not available for the selected slot provider.' });
    }

    const code = `SE-${Math.floor(1000 + Math.random() * 9000)}`;
    const insertRes = await client.query(
      `INSERT INTO bookings (code, customer_id, provider_id, service_id, slot_id, address, notes, total_price, status)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, 'REQUESTED')
       RETURNING *`,
      [code, req.user.id, service.provider_id, service.id, slot.id, address.trim(), notes.trim(), service.fixed_price]
    );
    const booking = insertRes.rows[0];

    await client.query(
      `INSERT INTO booking_status_history (booking_id, from_status, to_status, changed_by_role, changed_by_id, note)
       VALUES ($1, 'NEW', 'REQUESTED', 'CUSTOMER', $2, 'Booking requested (Pay After Service)')`,
      [booking.id, req.user.id]
    );
    await client.query(
      `INSERT INTO notifications (recipient_role, title, message, related_booking_code)
       VALUES ('PROVIDER', $1, $2, $3)`,
      [`New booking request (${code})`, `Customer requested ${service.title} on ${slot.slot_date}.`, code]
    );

    await client.query('COMMIT');
    return res.status(201).json({ data: booking });
  } catch (err) {
    await client.query('ROLLBACK');
    return next(err);
  } finally {
    client.release();
  }
});

// PATCH /api/bookings/:id/accept — Atomic Conflict-Safe Slot Lock
router.patch('/:id/accept', authenticate, requireRole('PROVIDER', 'ADMIN'), async (req, res, next) => {
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    const bookingRes = await client.query('SELECT * FROM bookings WHERE id = $1 FOR UPDATE', [req.params.id]);
    const booking = bookingRes.rows[0];
    if (!booking) {
      await client.query('ROLLBACK');
      return res.status(404).json({ error: 'Booking not found.' });
    }
    if (req.user.role === 'PROVIDER') {
      const ownCheck = await client.query(
        'SELECT id FROM provider_profiles WHERE id = $1 AND user_id = $2',
        [booking.provider_id, req.user.id]
      );
      if (ownCheck.rowCount === 0) {
        await client.query('ROLLBACK');
        return res.status(403).json({ error: 'Forbidden: you do not own this booking.' });
      }
    }
    if (booking.status !== 'REQUESTED') {
      await client.query('ROLLBACK');
      return res.status(400).json({ error: `Cannot accept booking in status ${booking.status}.` });
    }

    // Lock the slot row to serialize simultaneous acceptance requests
    const slotRes = await client.query('SELECT * FROM availability_slots WHERE id = $1 FOR UPDATE', [booking.slot_id]);
    const slot = slotRes.rows[0];
    if (slot.is_booked && slot.booked_by_booking_id !== booking.id) {
      await client.query('ROLLBACK');
      return res.status(409).json({
        error: 'Slot conflict blocked: another booking already locked this slot.',
      });
    }

    await client.query(
      `UPDATE availability_slots SET is_booked = TRUE, booked_by_booking_id = $1 WHERE id = $2`,
      [booking.id, booking.slot_id]
    );
    await client.query(
      `UPDATE bookings SET status = 'ACCEPTED', updated_at = NOW() WHERE id = $1`,
      [booking.id]
    );

    // Auto-reject competing REQUESTED bookings for the exact same slot
    const competing = await client.query(
      `UPDATE bookings SET status = 'REJECTED', updated_at = NOW()
       WHERE slot_id = $1 AND id != $2 AND status = 'REQUESTED'
       RETURNING id, code, customer_id`,
      [booking.slot_id, booking.id]
    );

    await client.query(
      `INSERT INTO booking_status_history (booking_id, from_status, to_status, changed_by_role, changed_by_id, note)
       VALUES ($1, 'REQUESTED', 'ACCEPTED', $2, $3, 'Slot locked atomically inside DB transaction')`,
      [booking.id, req.user.role, req.user.id]
    );

    for (const other of competing.rows) {
      await client.query(
        `INSERT INTO booking_status_history (booking_id, from_status, to_status, changed_by_role, note)
         VALUES ($1, 'REQUESTED', 'REJECTED', 'SYSTEM', $2)`,
        [other.id, `Auto-rejected: slot locked by ${booking.code} (conflict guard)`]
      );
      await client.query(
        `INSERT INTO notifications (recipient_user_id, recipient_role, title, message, related_booking_code)
         VALUES ($1, 'CUSTOMER', $2, $3, $4)`,
        [other.customer_id, `Slot unavailable (${other.code})`, 'Another request was accepted for this time window.', other.code]
      );
    }

    await client.query('COMMIT');
    return res.json({
      message: `Booking ${booking.code} accepted.`,
      auto_rejected_count: competing.rowCount,
    });
  } catch (err) {
    await client.query('ROLLBACK');
    if (err.code === '23505') {
      return res.status(409).json({ error: 'Slot conflict prevented by database unique index.' });
    }
    return next(err);
  } finally {
    client.release();
  }
});

// PATCH /api/bookings/:id/status (Enforces strict state machine transitions)
router.patch('/:id/status', authenticate, async (req, res, next) => {
  const client = await pool.connect();
  try {
    const { status: nextStatus, note = '' } = req.body;
    await client.query('BEGIN');
    const bRes = await client.query('SELECT * FROM bookings WHERE id = $1 FOR UPDATE', [req.params.id]);
    const booking = bRes.rows[0];
    if (!booking) {
      await client.query('ROLLBACK');
      return res.status(404).json({ error: 'Booking not found.' });
    }
    if (req.user.role === 'CUSTOMER' && booking.customer_id !== req.user.id) {
      await client.query('ROLLBACK');
      return res.status(403).json({ error: 'Forbidden: you can only update your own bookings.' });
    }
    if (req.user.role === 'PROVIDER') {
      const ownCheck = await client.query(
        'SELECT id FROM provider_profiles WHERE id = $1 AND user_id = $2',
        [booking.provider_id, req.user.id]
      );
      if (ownCheck.rowCount === 0) {
        await client.query('ROLLBACK');
        return res.status(403).json({ error: 'Forbidden: you do not own this booking.' });
      }
    }

    const allowed = ALLOWED_TRANSITIONS[booking.status]?.[req.user.role] || [];
    if (!allowed.includes(nextStatus)) {
      await client.query('ROLLBACK');
      return res.status(400).json({
        error: `Invalid transition: ${req.user.role} cannot move ${booking.status} -> ${nextStatus}.`,
      });
    }

    if (nextStatus === 'CANCELLED' && booking.status === 'ACCEPTED') {
      await client.query(
        `UPDATE availability_slots SET is_booked = FALSE, booked_by_booking_id = NULL WHERE id = $1`,
        [booking.slot_id]
      );
    }
    if (nextStatus === 'COMPLETED') {
      await client.query(
        `UPDATE provider_profiles SET completed_jobs = completed_jobs + 1 WHERE id = $1`,
        [booking.provider_id]
      );
    }

    await client.query(
      `UPDATE bookings SET status = $1, updated_at = NOW() WHERE id = $2`,
      [nextStatus, booking.id]
    );
    await client.query(
      `INSERT INTO booking_status_history (booking_id, from_status, to_status, changed_by_role, changed_by_id, note)
       VALUES ($1, $2, $3, $4, $5, $6)`,
      [booking.id, booking.status, nextStatus, req.user.role, req.user.id, note || `Moved to ${nextStatus}`]
    );

    await client.query('COMMIT');
    return res.json({ message: `Booking ${booking.code} updated to ${nextStatus}.` });
  } catch (err) {
    await client.query('ROLLBACK');
    return next(err);
  } finally {
    client.release();
  }
});

// POST /api/bookings/:id/review (Strictly 1 review per COMPLETED booking)
router.post('/:id/review', authenticate, requireRole('CUSTOMER'), async (req, res, next) => {
  const client = await pool.connect();
  try {
    const { rating, comment = '' } = req.body;
    const numericRating = Number(rating);
    if (!numericRating || numericRating < 1 || numericRating > 5) {
      return res.status(400).json({ error: 'Rating must be between 1 and 5.' });
    }
    await client.query('BEGIN');
    const bRes = await client.query('SELECT * FROM bookings WHERE id = $1', [req.params.id]);
    const booking = bRes.rows[0];
    if (!booking || booking.customer_id !== req.user.id) {
      await client.query('ROLLBACK');
      return res.status(403).json({ error: 'You can only review your own bookings.' });
    }
    if (booking.status !== 'COMPLETED') {
      await client.query('ROLLBACK');
      return res.status(400).json({ error: 'Only completed bookings can be reviewed.' });
    }

    const insertRev = await client.query(
      `INSERT INTO reviews (booking_id, customer_id, provider_id, rating, comment)
       VALUES ($1, $2, $3, $4, $5)
       RETURNING *`,
      [booking.id, req.user.id, booking.provider_id, numericRating, comment.trim()]
    );
    await client.query(
      `UPDATE provider_profiles p
       SET rating_avg = sub.avg_rating, total_reviews = sub.cnt
       FROM (SELECT ROUND(AVG(rating)::numeric, 1) AS avg_rating, COUNT(*)::int AS cnt
             FROM reviews WHERE provider_id = $1) sub
       WHERE p.id = $1`,
      [booking.provider_id]
    );
    await client.query('COMMIT');
    return res.status(201).json({ data: insertRev.rows[0] });
  } catch (err) {
    await client.query('ROLLBACK');
    if (err.code === '23505') {
      return res.status(409).json({ error: 'A review has already been submitted for this booking.' });
    }
    return next(err);
  } finally {
    client.release();
  }
});

module.exports = router;
