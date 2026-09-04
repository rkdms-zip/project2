const crypto = require("node:crypto");
const { signupTerms, validateSignupConsent } = require("./signup-terms");

// ID tokens are verified on BOTH lookup and completion. No pending user is stored.
function createGoogleAuth({ query, verifyToken, hashPassword }) {
  const userResponse = user => ({
    id: user.users_id, user_id: user.nickname || user.name,
    email: user.email, auth_provider: "google",
  });
  async function identity(req) {
    if (req.body.provider !== "google" || typeof req.body.id_token !== "string") {
      throw Object.assign(new Error("Google 인증 토큰이 필요합니다."), { status: 400 });
    }
    let payload;
    try { payload = await verifyToken(req.body.id_token); }
    catch (error) {
      if (error.status === 503) throw error;
      throw Object.assign(new Error("Google 인증이 만료되었습니다. 다시 로그인해주세요."), { status: 401 });
    }
    if (!payload?.sub || !payload.email || payload.email_verified !== true) {
      throw Object.assign(new Error("확인된 Google 계정 정보가 없습니다."), { status: 401 });
    }
    return payload;
  }
  async function find(sub) {
    const rows = await query(
      "SELECT users_id, name, nickname, email FROM users WHERE auth_provider = 'google' AND provider_subject = ?",
      [sub]);
    return rows[0];
  }
  function failure(res, error) {
    if (error.status) return res.status(error.status).json({ message: error.message });
    console.error("Google 회원 처리 실패:", error.code || error.name);
    return res.status(500).json({ message: "Google 회원 처리에 실패했습니다." });
  }
  return {
    async login(req, res) {
      try {
        const payload = await identity(req);
        const user = await find(payload.sub);
        if (user) return res.json({ signup_required: false, user: userResponse(user) });
        return res.json({ signup_required: true, email: payload.email });
      } catch (error) { return failure(res, error); }
    },
    async complete(req, res) {
      try {
        const payload = await identity(req);
        const nickname = typeof req.body.nickname === "string" ? req.body.nickname.trim() : "";
        if (!/^[가-힣a-zA-Z0-9_]{2,20}$/.test(nickname)) {
          return res.status(400).json({ message: "닉네임은 한글, 영문, 숫자, 밑줄 2~20자로 입력해주세요." });
        }
        const consentError = validateSignupConsent(req.body);
        if (consentError) return res.status(consentError.status).json({ message: consentError.message });
        const version = signupTerms.terms_version;
        const existing = await find(payload.sub);
        if (existing) return res.json({ user: userResponse(existing) });
        // Random internal name preserves existing UNIQUE(name) and foreign keys.
        const name = `g_${crypto.randomBytes(16).toString("hex")}`;
        const password = await hashPassword(crypto.randomBytes(32).toString("hex"), 10);
        try {
          const result = await query(
            `INSERT INTO users (name, email, password, auth_provider, provider_subject,
              nickname, terms_version, terms_agreed_at, privacy_agreed_at)
             VALUES (?, ?, ?, 'google', ?, ?, ?, NOW(), NOW())`,
            [name, payload.email, password, payload.sub, nickname, version]);
          return res.status(201).json({ user: userResponse({ users_id: result.insertId, name, nickname, email: payload.email }) });
        } catch (error) {
          if (error.code === "ER_DUP_ENTRY") {
            const user = await find(payload.sub);
            if (user) return res.json({ user: userResponse(user) });
            return res.status(409).json({ message: "이미 등록된 계정 정보입니다." });
          }
          throw error;
        }
      } catch (error) { return failure(res, error); }
    },
  };
}
module.exports = { createGoogleAuth };
