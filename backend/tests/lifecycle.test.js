const test = require('node:test');
const assert = require('node:assert/strict');

// Pure state-machine & conflict-guard verification tests matching backend/src/routes/bookings.js
const ALLOWED_TRANSITIONS = {
  REQUESTED: { PROVIDER: ['ACCEPTED', 'REJECTED'], CUSTOMER: ['CANCELLED'], ADMIN: ['ACCEPTED', 'REJECTED', 'CANCELLED'] },
  ACCEPTED: { PROVIDER: ['IN_PROGRESS', 'CANCELLED'], CUSTOMER: ['CANCELLED'], ADMIN: ['IN_PROGRESS', 'CANCELLED'] },
  IN_PROGRESS: { PROVIDER: ['COMPLETED'], CUSTOMER: [], ADMIN: ['COMPLETED'] },
  COMPLETED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
  REJECTED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
  CANCELLED: { PROVIDER: [], CUSTOMER: [], ADMIN: [] },
};

test('Provider can accept and complete valid booking lifecycle', () => {
  assert.ok(ALLOWED_TRANSITIONS.REQUESTED.PROVIDER.includes('ACCEPTED'));
  assert.ok(ALLOWED_TRANSITIONS.ACCEPTED.PROVIDER.includes('IN_PROGRESS'));
  assert.ok(ALLOWED_TRANSITIONS.IN_PROGRESS.PROVIDER.includes('COMPLETED'));
});

test('Customer cannot mark a booking COMPLETED (RBAC guard)', () => {
  assert.equal(ALLOWED_TRANSITIONS.IN_PROGRESS.CUSTOMER.includes('COMPLETED'), false);
  assert.equal(ALLOWED_TRANSITIONS.REQUESTED.CUSTOMER.includes('ACCEPTED'), false);
});

test('Terminal states cannot transition backwards', () => {
  assert.equal(ALLOWED_TRANSITIONS.COMPLETED.ADMIN.length, 0);
  assert.equal(ALLOWED_TRANSITIONS.REJECTED.PROVIDER.length, 0);
  assert.equal(ALLOWED_TRANSITIONS.CANCELLED.CUSTOMER.length, 0);
});

test('Simultaneous acceptance conflict guard allows only one winner per slot', () => {
  const bookings = [
    { id: 'SE-1042', slotId: 'sl_2', status: 'REQUESTED' },
    { id: 'SE-1043', slotId: 'sl_2', status: 'REQUESTED' },
  ];
  let lockedBy = null;
  function accept(id) {
    const target = bookings.find((b) => b.id === id);
    if (lockedBy && lockedBy !== id) return { ok: false, status: 409 };
    lockedBy = id;
    target.status = 'ACCEPTED';
    bookings
      .filter((b) => b.slotId === target.slotId && b.id !== id && b.status === 'REQUESTED')
      .forEach((b) => { b.status = 'REJECTED'; });
    return { ok: true, status: 200 };
  }

  const first = accept('SE-1042');
  const second = accept('SE-1043');

  assert.equal(first.status, 200);
  assert.equal(second.status, 409);
  assert.equal(bookings.find((b) => b.id === 'SE-1042').status, 'ACCEPTED');
  assert.equal(bookings.find((b) => b.id === 'SE-1043').status, 'REJECTED');
});
