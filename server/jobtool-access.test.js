const test = require('node:test');
const assert = require('node:assert/strict');
const { issueToken, authenticate, createAuthenticate, createJobtoolAccess } = require('./jobtool-access');

test('persisted login session works with a fresh middleware instance after restart', async () => {
  const token = 'a'.repeat(64);
  const query = async (sql, values) => {
    assert.match(sql, /expires_at > NOW\(\)/);
    assert.deepEqual(values, [require('node:crypto').createHash('sha256').update(token).digest('hex')]);
    return [{ users_id: 12 }];
  };
  for (let i = 0; i < 2; i++) {
    const req = { headers: { authorization: 'Bearer ' + token } };
    let allowed = false;
    await createAuthenticate(query)(req, response(), () => { allowed = true; });
    assert.equal(allowed, true);
    assert.equal(req.authUserId, 12);
  }
});

test('unknown persistent sessions and database failure never authenticate', async () => {
  const req = { headers: { authorization: 'Bearer ' + 'b'.repeat(64) } };
  const res = response();
  await createAuthenticate(async () => [])(req, res, () => assert.fail('must reject'));
  assert.equal(res.code, 401);
  await createAuthenticate(async () => { throw new Error('offline'); })(req, res, () => assert.fail('must reject'));
  assert.equal(res.code, 503);
});

function response() {
  return {
    code: 200,
    status(value) { this.code = value; return this; },
    set() {},
    json(value) { this.body = value; return this; },
  };
}

test('verified token supplies account identity, ignoring caller supplied user ID', () => {
  const req = { headers: { authorization: 'Bearer ' + issueToken(12) }, body: { users_id: 99 } };
  let next = false;
  authenticate(req, response(), () => { next = true; });
  assert.equal(next, true);
  assert.equal(req.authUserId, 12);
});

test('missing, malformed, altered and expired tokens fail authentication', () => {
  const originalNow = Date.now;
  let expired;
  try {
    Date.now = () => originalNow() - 8 * 86400000;
    expired = issueToken(12);
  } finally {
    Date.now = originalNow;
  }
  for (const token of ['', 'bad.token', issueToken(12) + 'altered', expired]) {
    const res = response();
    authenticate({ headers: { authorization: 'Bearer ' + token } }, res, () => assert.fail('must reject'));
    assert.equal(res.code, 401);
  }
});

test('only DB purchase value 1 grants access', async () => {
  for (const value of [0, 1, '0', '1', null, 2]) {
    const service = createJobtoolAccess(async (sql, parameters) => {
      assert.match(sql, /FROM users WHERE users_id = \?/);
      assert.deepEqual(parameters, [12]);
      return [{ jobtool_purchased: value }];
    });
    const res = response();
    await service.status({ authUserId: 12 }, res);
    assert.equal(res.body.purchased, Number(value) === 1);
    let allowed = false;
    await service.requirePurchase({ authUserId: 12 }, res, () => { allowed = true; });
    assert.equal(allowed, Number(value) === 1);
    if (!allowed) assert.equal(res.code, 403);
  }
});

test('subsequent checks observe purchase and cancellation changes', async () => {
  let value = 0;
  const service = createJobtoolAccess(async () => [{ jobtool_purchased: value }]);
  for (value of [0, 1, 0]) {
    const res = response();
    await service.status({ authUserId: 12 }, res);
    assert.equal(res.body.purchased, value === 1);
  }
});

test('deleted account must log in again', async () => {
  const service = createJobtoolAccess(async () => []);
  const res = response();
  await service.status({ authUserId: 12 }, res);
  assert.equal(res.code, 401);
});

test('missing column or unavailable DB never becomes a purchase decision', async () => {
  for (const code of ['ER_BAD_FIELD_ERROR', 'ECONNREFUSED']) {
    const service = createJobtoolAccess(async () => { throw Object.assign(new Error(), { code }); });
    const res = response();
    await service.status({ authUserId: 12 }, res);
    assert.equal(res.code, 503);
    assert.equal(res.body.purchased, undefined);
    await service.requirePurchase({ authUserId: 12 }, res, () => assert.fail('must not grant access'));
    assert.equal(res.code, 503);
  }
});
