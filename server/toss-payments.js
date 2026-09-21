const crypto = require('node:crypto');
const axios = require('axios');

const PRICE = 990;
const fail = (status, message) => Object.assign(new Error(message), { status });

function configuration(env) {
  if (!/^test_ck_[A-Za-z0-9]+$/.test(env.TOSS_CLIENT_KEY || '')
      || !/^test_sk_[A-Za-z0-9]+$/.test(env.TOSS_SECRET_KEY || '')) {
    throw fail(503, '토스 테스트 결제 설정이 준비되지 않았습니다.');
  }
  return { clientKey: env.TOSS_CLIENT_KEY, secretKey: env.TOSS_SECRET_KEY };
}

function verifyPayment(payment, order, paymentKey) {
  if (payment.status !== 'DONE' || payment.orderId !== order.order_id
      || payment.paymentKey !== paymentKey || payment.totalAmount !== PRICE
      || payment.currency !== 'KRW' || payment.balanceAmount !== PRICE) {
    throw fail(409, '결제 승인 정보를 확인하지 못했습니다.');
  }
}

function createTossPayments({ pool, env = process.env, http = axios }) {
  const rows = async (connection, sql, values) => (await connection.query(sql, values))[0];

  async function createOrder(userId) {
    configuration(env);
    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();
      const users = await rows(connection,
        'SELECT jobtool_purchased FROM users WHERE users_id = ? FOR UPDATE', [userId]);
      if (!users.length) throw fail(401, '다시 로그인해주세요.');
      if (Number(users[0].jobtool_purchased) === 1) {
        await connection.commit();
        return { purchased: true };
      }
      const existing = await rows(connection,
        'SELECT * FROM jobtool_payment_orders WHERE users_id = ? FOR UPDATE', [userId]);
      let order = existing[0];
      if (order && order.status !== 'PENDING') {
        throw fail(409, '기존 결제 내역을 확인해야 합니다. 다시 결제하지 마세요.');
      }
      if (!order) {
        order = { order_id: 'jobtool_' + crypto.randomUUID(), checkout_token: crypto.randomBytes(32).toString('hex') };
        await rows(connection, `INSERT INTO jobtool_payment_orders
          (order_id, users_id, amount, checkout_token, expires_at)
          VALUES (?, ?, ?, ?, DATE_ADD(NOW(), INTERVAL 24 HOUR))`,
        [order.order_id, userId, PRICE, order.checkout_token]);
      } else {
        // Reuse the same order on retries so double taps cannot create a second charge.
        await rows(connection, `UPDATE jobtool_payment_orders SET expires_at = DATE_ADD(NOW(), INTERVAL 24 HOUR)
          WHERE order_id = ?`, [order.order_id]);
      }
      await connection.commit();
      return { purchased: false, checkout_path: '/payments/jobtool/checkout/' + order.checkout_token };
    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }
  }

  async function findOrder(token) {
    if (typeof token !== 'string' || !/^[a-f0-9]{64}$/.test(token)) throw fail(400, '유효하지 않은 결제 요청입니다.');
    const orders = await rows(pool,
      'SELECT * FROM jobtool_payment_orders WHERE checkout_token = ? AND expires_at > NOW()', [token]);
    if (!orders.length) throw fail(410, '결제 요청이 만료됐습니다. 앱에서 다시 시작해주세요.');
    return orders[0];
  }

  async function confirm({ token, orderId, paymentKey, amount }) {
    const config = configuration(env);
    if (typeof orderId !== 'string' || typeof paymentKey !== 'string' || !paymentKey
        || paymentKey.length > 200 || amount !== PRICE) throw fail(400, '결제 정보가 일치하지 않습니다.');
    const initial = await findOrder(token);
    if (initial.order_id !== orderId || initial.amount !== PRICE) throw fail(400, '주문 정보가 일치하지 않습니다.');
    const connection = await pool.getConnection();
    try {
      await connection.beginTransaction();
      // All paths lock the user before the order to avoid deadlocks.
      const users = await rows(connection, 'SELECT users_id FROM users WHERE users_id = ? FOR UPDATE', [initial.users_id]);
      if (!users.length) throw fail(401, '회원 정보를 찾을 수 없습니다.');
      const orders = await rows(connection, 'SELECT * FROM jobtool_payment_orders WHERE order_id = ? FOR UPDATE', [orderId]);
      const order = orders[0];
      if (!order || order.checkout_token !== token || order.amount !== PRICE
          || (order.payment_key && order.payment_key !== paymentKey)) throw fail(409, '주문 정보가 일치하지 않습니다.');
      if (order.status === 'PAID') {
        await connection.commit();
        return { purchased: true };
      }
      const options = { timeout: 15000, headers: {
        Authorization: 'Basic ' + Buffer.from(config.secretKey + ':').toString('base64'),
        'Idempotency-Key': orderId,
      } };
      let payment;
      try {
        // Recover approval if the preceding response/DB commit was lost.
        const result = await http.get('https://api.tosspayments.com/v1/payments/' + encodeURIComponent(paymentKey), options);
        payment = result.data;
      } catch (error) {
        if (error.response?.status !== 404) throw fail(502, '결제 확인에 실패했습니다. 이 화면에서 다시 확인해주세요.');
      }
      if (!payment || payment.status === 'IN_PROGRESS') {
        try {
          const result = await http.post('https://api.tosspayments.com/v1/payments/confirm',
            { paymentKey, orderId, amount: PRICE }, options);
          payment = result.data;
        } catch {
          throw fail(502, '결제 승인을 확인하지 못했습니다. 이 화면에서 다시 확인해주세요.');
        }
      }
      verifyPayment(payment, order, paymentKey);
      await rows(connection, `UPDATE jobtool_payment_orders SET status = 'PAID', payment_key = ?, paid_at = NOW()
        WHERE order_id = ?`, [paymentKey, orderId]);
      await rows(connection, `UPDATE users SET jobtool_purchased = 1,
        jobtool_purchased_at = COALESCE(jobtool_purchased_at, NOW()) WHERE users_id = ?`, [order.users_id]);
      await connection.commit();
      return { purchased: true };
    } catch (error) {
      await connection.rollback();
      throw error;
    } finally {
      connection.release();
    }
  }

  return { createOrder, findOrder, confirm, clientKey: () => configuration(env).clientKey };
}

function installTossPayments(app, { authenticate, ...dependencies }) {
  const service = createTossPayments(dependencies);
  const page = require('./toss-payment-pages');
  const safeHeaders = (req, res, next) => {
    res.set({ 'Cache-Control': 'no-store', 'Referrer-Policy': 'no-referrer', 'X-Content-Type-Options': 'nosniff', 'X-Frame-Options': 'DENY' });
    next();
  };
  app.use('/payments/jobtool', safeHeaders);
  app.post('/api/jobtool/payment-order', authenticate, async (req, res) => {
    res.set('Cache-Control', 'no-store');
    try { res.json(await service.createOrder(req.authUserId)); }
    catch (error) { res.status(error.status || 503).json({ message: error.status ? error.message : '결제 서버 준비 상태를 확인해주세요.' }); }
  });
  app.get('/payments/jobtool/checkout/:token', async (req, res) => {
    try {
      const order = await service.findOrder(req.params.token);
      res.type('html').send(order.status === 'PAID' ? page.finished() : page.checkout(order, service.clientKey()));
    } catch (error) { res.status(error.status || 503).type('html').send(page.error()); }
  });
  app.get('/payments/jobtool/success', (req, res) => res.type('html').send(page.success()));
  app.get('/payments/jobtool/fail', (req, res) => res.type('html').send(page.cancelled()));
  app.post('/payments/jobtool/confirm', async (req, res) => {
    try { res.json(await service.confirm(req.body)); }
    catch (error) { res.status(error.status || 503).json({ message: error.status ? error.message : '구매 내역 저장에 실패했습니다. 같은 화면에서 다시 확인해주세요.' }); }
  });
}

module.exports = { PRICE, configuration, verifyPayment, createTossPayments, installTossPayments };
