const test = require('node:test');
const assert = require('node:assert/strict');
const { EventEmitter } = require('node:events');
const { createInterviewService, createInterviewHandler, validateInput, validateQuestions } = require('./interview');

const input = { jobRole: '안드로이드 개발자', careerLevel: '신입', requiredCompetencies: 'Kotlin, 협업',
  coverLetter: '학교 팀 프로젝트에서 앱의 검색 화면과 오류 처리를 구현했습니다.', companyIndustry: '핀테크' };
const env = { OPENAI_API_KEY: 'test', NAVER_CLIENT_ID: 'test', NAVER_CLIENT_SECRET: 'test' };
const now = () => Date.parse('2026-09-07T12:00:00Z');
function questions(count = 12, sources = []) {
  const categories = ['role', 'competency', 'experience'];
  return { questions: Array.from({ length: count }, (_, i) => ({
    category: categories[i % 3], question: '상황 ' + (i + 1) + '에서 업무 문제를 어떻게 해결하시겠습니까?',
    sourceIds: sources.length && i === 0 ? [sources[0].id] : []
  })) };
}
function openai(data) {
  return { data: { status: 'completed', output: [{ type: 'message', content: [{ type: 'output_text', text: JSON.stringify(data) }] }] } };
}
function mockHttp({ searchFails = false, count = 12 } = {}) {
  const requests = [];
  return { requests,
    async post(url, body, options) {
      assert.equal(url, 'https://api.openai.com/v1/responses');
      assert.equal(options.headers.Authorization, 'Bearer test');
      assert.equal(body.model, 'gpt-4.1-mini');
      assert.equal(body.store, false);
      assert.equal(body.text.format.type, 'json_schema');
      assert.equal(body.text.format.strict, true);
      const checkSchema = schema => {
        if (schema.type === 'object') {
          assert.equal(schema.additionalProperties, false);
          assert.deepEqual([...schema.required].sort(), Object.keys(schema.properties).sort());
          Object.values(schema.properties).forEach(checkSchema);
        }
        if (schema.items) checkSchema(schema.items);
      };
      checkSchema(body.text.format.schema);
      const data = JSON.parse(body.input[0].content);
      requests.push({ url, data });
      if (!data.applicant) return openai({ newsQuery: '안드로이드 보안' });
      assert.equal(body.text.format.schema.properties.questions.minItems, 1);
      assert.equal(body.text.format.schema.properties.questions.maxItems, 20);
      assert.deepEqual(body.text.format.schema.properties.questions.items.properties.category.enum,
        ['role', 'competency', 'experience']);
      return openai(questions(count, data.sources));
    },
    async get(url, options) {
      requests.push({ url, params: options.params });
      if (searchFails) throw new Error('upstream unavailable');
      if (url.includes('naver')) return { data: { items: [
        { title: '<b>모바일</b> 보안 변화', description: '모바일 앱의 개인정보 보호 기술 변화', originallink: 'https://example.com/news', pubDate: '2026-09-05' },
        { title: '모바일 보안 변화', description: '중복 기사', originallink: 'https://example.com/duplicate', pubDate: '2026-09-05' },
        { title: '오래된 기사', description: '과거 뉴스', originallink: 'https://example.com/old', pubDate: '2020-01-01' },
        { title: '잘못된 링크', description: '내용', originallink: 'javascript:alert(1)', pubDate: '2026-09-05' }
      ] } };
      throw new Error('Unexpected external API: ' + url);
    }
  };
}

test('required fields and bounded input are checked on the server', () => {
  assert.deepEqual(validateInput(input), input);
  for (const key of ['jobRole', 'careerLevel', 'requiredCompetencies', 'coverLetter']) {
    assert.throws(() => validateInput({ ...input, [key]: ' ' }), { status: 400 });
  }
  assert.throws(() => validateInput({ ...input, coverLetter: 'a'.repeat(12001) }), { status: 400 });
  assert.throws(() => validateInput({ ...input, companyIndustry: {} }), { status: 400 });
});

test('accepts 1 to 20 questions and rejects empty or oversized results', () => {
  for (const count of [1, 12, 20]) assert.equal(validateQuestions(questions(count), []).length, count);
  for (const count of [0, 21]) assert.throws(() => validateQuestions(questions(count), []), { status: 502 });
});

test('news filters stale, duplicate and unsafe results', async () => {
  const service = createInterviewService({ http: mockHttp(), env, now });
  const news = await service.newsSearch('안드로이드');
  assert.equal(news.length, 1);
  assert.equal(news[0].title, '모바일 보안 변화');
});

test('generates cited questions; resume is not sent to search providers or query planner', async () => {
  const http = mockHttp();
  const result = await createInterviewService({ http, env, now }).generate(input);
  assert.equal(result.questions.length, 12);
  assert.deepEqual(Object.keys(result), ['questions']);
  assert.ok(result.questions.every(q => ['role', 'competency', 'experience'].includes(q.category)));
  assert.equal(result.questions.filter(q => q.sources.length).length, 1);
  assert.equal(http.requests[0].data.coverLetter, undefined);
  for (const request of http.requests.filter(r => r.params)) {
    assert.ok(!JSON.stringify(request).includes(input.coverLetter));
  }
});

test('news failures generate input-based questions without fallback notices', async () => {
  const result = await createInterviewService({ http: mockHttp({ searchFails: true, count: 8 }), env, now }).generate(input);
  assert.equal(result.questions.length, 8);
  assert.deepEqual(Object.keys(result), ['questions']);
  assert.ok(result.questions.every(q => q.sources.length === 0));
});

test('rejects invented references, duplicate questions and old categories', () => {
  const invalid = questions(); invalid.questions[0].sourceIds = ['invented'];
  assert.throws(() => validateQuestions(invalid, []), { status: 502 });
  const duplicate = questions(); duplicate.questions[1].question = duplicate.questions[0].question;
  assert.throws(() => validateQuestions(duplicate, []), { status: 502 });
  for (const category of ['news', 'company', 'jd', 'paper']) {
    const invalidCategory = questions(); invalidCategory.questions[0].category = category;
    assert.throws(() => validateQuestions(invalidCategory, []), { status: 502 });
  }
});

test('missing OpenAI key returns a safe configuration error before any provider call', async () => {
  await assert.rejects(createInterviewService({ env: {}, http: mockHttp(), now }).generate(input), { status: 503 });
});

test('incomplete, refused and malformed OpenAI responses are rejected', async () => {
  for (const data of [
    { status: 'incomplete', output: [] },
    { status: 'completed', output: [{ type: 'message', content: [{ type: 'refusal', refusal: 'Cannot comply' }] }] },
    { status: 'completed', output: [{ type: 'message', content: [{ type: 'output_text', text: 'invalid json' }] }] }
  ]) {
    const http = { post: async () => ({ data }) };
    await assert.rejects(createInterviewService({ http, env, now }).generate(input), { status: 502 });
  }
});

test('handler does not expose upstream API keys or applicant data on failure', async () => {
  const handler = createInterviewHandler({ generate: async () => { throw new Error('secret-key and resume'); } });
  const res = new EventEmitter();
  res.status = status => { res.statusCode = status; return res; };
  res.json = body => { res.body = body; res.writableEnded = true; };
  await handler({ body: input }, res);
  assert.equal(res.statusCode, 502);
  assert.ok(!JSON.stringify(res.body).includes('secret-key'));
});
