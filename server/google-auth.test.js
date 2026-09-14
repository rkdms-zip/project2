const test = require("node:test");
const assert = require("node:assert/strict");
const { createGoogleAuth } = require("./google-auth");
const { signupTerms } = require("./signup-terms");

function setup({ existing = false, invalid = false, duplicate = false, nameTaken = false, nameRace = false, accountConflict = false } = {}) {
  const calls = [];
  let stored = existing;
  const user = { users_id: 12, name: "청온", email: "same@example.com" };
  const handler = createGoogleAuth({
    verifyToken: async token => {
      if (invalid || token !== "verified-token") throw new Error("Invalid token");
      return { sub: "google-subject", email: user.email, email_verified: true };
    },
    hashPassword: async () => "hash",
    query: async (sql, values) => {
      calls.push({ sql, values });
      if (sql.includes("WHERE name = ?")) return nameTaken || (nameRace && calls.some(c => c.sql.startsWith("INSERT"))) ? [user] : [];
      if (sql.startsWith("SELECT")) return stored ? [user] : [];
      if (sql.startsWith("UPDATE")) return { affectedRows: stored ? 1 : 0 };
      stored = !nameRace && !accountConflict;
      if (duplicate || nameRace || accountConflict) throw Object.assign(new Error(), { code: "ER_DUP_ENTRY" });
      return { insertId: 12 };
    },
  });
  const req = { body: { provider: "google", id_token: "verified-token", name: "청온",
    terms_agreed: true, privacy_agreed: true, terms_version: signupTerms.terms_version } };
  const res = { code: 200, status(n) { this.code = n; return this; }, json(body) { this.body = body; return this; } };
  return { handler, req, res, calls };
}
test("new Google lookup creates no user and looks up subject, never email", async () => {
  const t = setup(); await t.handler.login(t.req, t.res);
  assert.equal(t.res.body.signup_required, true);
  assert.equal(t.calls.length, 1);
  assert.match(t.calls[0].sql, /auth_provider = 'google' AND provider_subject = \?/);
  assert.deepEqual(t.calls[0].values, ["google-subject"]);
});
test("existing Google member logs in with saved nickname", async () => {
  const t = setup({ existing: true }); await t.handler.login(t.req, t.res);
  assert.equal(t.res.body.user.user_id, "청온"); assert.equal(t.res.body.signup_required, false);
});
test("invalid token cannot query or insert on either endpoint", async () => {
  for (const action of ["login", "complete"]) {
    const t = setup({ invalid: true }); await t.handler[action](t.req, t.res);
    assert.equal(t.res.code, 401); assert.equal(t.calls.length, 0);
  }
});
test("completion requires strict boolean consents, valid nickname and current terms", async () => {
  for (const overrides of [{ terms_agreed: false }, { privacy_agreed: "true" }, { name: "x" }, { terms_version: "old" }]) {
    const t = setup(); Object.assign(t.req.body, overrides); await t.handler.complete(t.req, t.res);
    assert.ok(t.res.code === 400 || t.res.code === 409); assert.equal(t.calls.length, 0);
  }
});
test("completion inserts verified identity and consent atomically, ignores forged profile", async () => {
  const t = setup(); t.req.body.email = "forged@example.com"; t.req.body.sub = "forged";
  await t.handler.complete(t.req, t.res);
  assert.equal(t.res.code, 201);
  const insert = t.calls.find(c => c.sql.startsWith("INSERT"));
  assert.equal(insert.values[1], "same@example.com"); assert.equal(insert.values[3], "google-subject");
  assert.match(insert.sql, /terms_agreed_at, privacy_agreed_at/);
  assert.equal(t.res.body.user.user_id, "청온");
  assert.deepEqual(insert.values, ["청온", "same@example.com", "hash", "google-subject", signupTerms.terms_version]);
  assert.doesNotMatch(insert.sql, /nickname/);
  assert.equal((insert.sql.match(/\?/g) || []).length, insert.values.length);
});
test("new signup works without externally configured terms URLs", async () => {
  const previous = [process.env.TERMS_URL, process.env.PRIVACY_URL, process.env.SIGNUP_TERMS_VERSION];
  try {
    delete process.env.TERMS_URL;
    delete process.env.PRIVACY_URL;
    delete process.env.SIGNUP_TERMS_VERSION;
    const t = setup(); await t.handler.complete(t.req, t.res);
    assert.equal(t.res.code, 201);
    assert.ok(signupTerms.terms_text.length > 0 && signupTerms.privacy_text.length > 0);
  } finally {
    ["TERMS_URL", "PRIVACY_URL", "SIGNUP_TERMS_VERSION"].forEach((key, i) => {
      if (previous[i] === undefined) delete process.env[key]; else process.env[key] = previous[i];
    });
  }
});
test("repeat completion and concurrent insert return existing account", async () => {
  for (const options of [{ existing: true }, { duplicate: true }]) {
    const t = setup(options); await t.handler.complete(t.req, t.res);
    assert.equal(t.res.code, 200); assert.equal(t.res.body.user.id, 12);
  }
});

test("taken nickname is rejected before insertion across all providers", async () => {
  const t = setup({ nameTaken: true });
  t.req.body.name = " 청온 ";
  await t.handler.complete(t.req, t.res);
  assert.equal(t.res.code, 409);
  assert.equal(t.res.body.code, "NICKNAME_TAKEN");
  assert.ok(!t.calls.some(c => c.sql.startsWith("INSERT")));
  const check = t.calls.find(c => c.sql.includes("WHERE name = ?"));
  assert.deepEqual(check.values, ["청온"]);
  assert.doesNotMatch(check.sql, /auth_provider/);
});

test("concurrent nickname conflict is distinguished from account conflict", async () => {
  for (const [options, code] of [[{ nameRace: true }, "NICKNAME_TAKEN"], [{ accountConflict: true }, "ACCOUNT_CONFLICT"]]) {
    const t = setup(options); await t.handler.complete(t.req, t.res);
    assert.equal(t.res.code, 409); assert.equal(t.res.body.code, code);
    assert.equal(t.res.body.user, undefined);
  }
});

test("terms conflict has its own code and existing member bypasses nickname check", async () => {
  const stale = setup(); stale.req.body.terms_version = "old";
  await stale.handler.complete(stale.req, stale.res);
  assert.equal(stale.res.body.code, "TERMS_CHANGED");
  const member = setup({ existing: true, nameTaken: true });
  await member.handler.complete(member.req, member.res);
  assert.equal(member.res.code, 200);
  assert.ok(!member.calls.some(c => c.sql.includes("WHERE name = ?")));
});
