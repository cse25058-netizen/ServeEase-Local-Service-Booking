const express = require('express');
const { pool } = require('../db');
const { authenticate, requireRole } = require('../middleware/auth');

const router = express.Router();

// GET /api/services?category=&q=&page=1&limit=20
router.get('/', async (req, res, next) => {
  try {
    const { category, q = '', page = '1', limit = '20' } = req.query;
    const pageNum = Math.max(1, parseInt(page, 10) || 1);
    const limitNum = Math.min(50, Math.max(1, parseInt(limit, 10) || 20));
    const offset = (pageNum - 1) * limitNum;

    const params = [];
    const conditions = ["p.approval_status = 'APPROVED'", 's.is_available = TRUE'];

    if (category) {
      params.push(String(category).toUpperCase());
      conditions.push(`s.category = $${params.length}`);
    }
    if (String(q).trim()) {
      params.push(`%${String(q).trim().toLowerCase()}%`);
      conditions.push(
        `(LOWER(s.title) LIKE $${params.length} OR LOWER(p.business_name) LIKE $${params.length} OR LOWER(p.service_area) LIKE $${params.length})`
      );
    }

    const where = conditions.join(' AND ');
    params.push(limitNum, offset);

    const { rows } = await pool.query(
      `SELECT s.*, p.business_name, p.service_area, p.rating_avg, p.total_reviews, p.verified_badge,
              (SELECT COUNT(*)::int FROM availability_slots sl WHERE sl.provider_id = p.id AND sl.is_booked = FALSE) AS open_slot_count
       FROM services s
       JOIN provider_profiles p ON p.id = s.provider_id
       WHERE ${where}
       ORDER BY p.rating_avg DESC, s.fixed_price ASC
       LIMIT $${params.length - 1} OFFSET $${params.length}`,
      params
    );

    return res.json({ data: rows, page: pageNum, limit: limitNum });
  } catch (err) {
    return next(err);
  }
});

// GET /api/services/:providerId/slots
router.get('/:providerId/slots', async (req, res, next) => {
  try {
    const { rows } = await pool.query(
      `SELECT id, provider_id, slot_date, time_window, is_booked
       FROM availability_slots
       WHERE provider_id = $1
       ORDER BY slot_date ASC, time_window ASC`,
      [req.params.providerId]
    );
    return res.json({ data: rows });
  } catch (err) {
    return next(err);
  }
});

// POST /api/services (Provider only)
router.post('/', authenticate, requireRole('PROVIDER'), async (req, res, next) => {
  try {
    const { category, title, description, fixed_price, duration_minutes } = req.body;
    if (!category || !title || !fixed_price || !duration_minutes) {
      return res.status(400).json({ error: 'category, title, fixed_price, and duration_minutes are required.' });
    }
    const prov = await pool.query('SELECT id FROM provider_profiles WHERE user_id = $1', [req.user.id]);
    if (!prov.rows[0]) {
      return res.status(403).json({ error: 'No provider profile found for this user.' });
    }
    const { rows } = await pool.query(
      `INSERT INTO services (provider_id, category, title, description, fixed_price, duration_minutes)
       VALUES ($1, $2, $3, $4, $5, $6)
       RETURNING *`,
      [prov.rows[0].id, category, title.trim(), (description || '').trim(), Number(fixed_price), Number(duration_minutes)]
    );
    return res.status(201).json({ data: rows[0] });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
