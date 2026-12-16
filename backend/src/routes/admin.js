const express = require('express');
const { pool } = require('../db');
const { authenticate, requireRole } = require('../middleware/auth');

const router = express.Router();

// GET /api/admin/providers
router.get('/providers', authenticate, requireRole('ADMIN'), async (_req, res, next) => {
  try {
    const { rows } = await pool.query(
      `SELECT p.*, u.name AS owner_name, u.email
       FROM provider_profiles p
       JOIN users u ON u.id = p.user_id
       ORDER BY p.approval_status ASC, p.created_at DESC`
    );
    return res.json({ data: rows });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/admin/providers/:id/approval
router.patch('/providers/:id/approval', authenticate, requireRole('ADMIN'), async (req, res, next) => {
  try {
    const { approval_status } = req.body;
    if (!['APPROVED', 'PENDING', 'SUSPENDED'].includes(approval_status)) {
      return res.status(400).json({ error: 'Invalid approval_status.' });
    }
    const verified = approval_status === 'APPROVED';
    const { rows } = await pool.query(
      `UPDATE provider_profiles SET approval_status = $1, verified_badge = $2 WHERE id = $3 RETURNING *`,
      [approval_status, verified, req.params.id]
    );
    if (!rows[0]) return res.status(404).json({ error: 'Provider not found.' });
    return res.json({ data: rows[0] });
  } catch (err) {
    return next(err);
  }
});

// GET /api/admin/complaints
router.get('/complaints', authenticate, requireRole('ADMIN'), async (_req, res, next) => {
  try {
    const { rows } = await pool.query(
      `SELECT c.*, b.code AS booking_code, u.name AS customer_name, p.business_name AS provider_name
       FROM complaints c
       JOIN bookings b ON b.id = c.booking_id
       JOIN users u ON u.id = c.customer_id
       JOIN provider_profiles p ON p.id = c.provider_id
       ORDER BY c.created_at DESC`
    );
    return res.json({ data: rows });
  } catch (err) {
    return next(err);
  }
});

// PATCH /api/admin/complaints/:id/resolve
router.patch('/complaints/:id/resolve', authenticate, requireRole('ADMIN'), async (req, res, next) => {
  try {
    const { status = 'RESOLVED', resolution_note = '' } = req.body;
    const { rows } = await pool.query(
      `UPDATE complaints SET status = $1, resolution_note = $2, resolved_by = $3 WHERE id = $4 RETURNING *`,
      [status, resolution_note.trim(), req.user.id, req.params.id]
    );
    if (!rows[0]) return res.status(404).json({ error: 'Complaint not found.' });
    return res.json({ data: rows[0] });
  } catch (err) {
    return next(err);
  }
});

module.exports = router;
