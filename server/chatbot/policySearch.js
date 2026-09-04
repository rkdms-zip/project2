// policySearch
// 정책 관련 질문이 들어오면 DB에서 검색하고 반환

// 사용자의 정책 관련 질문에서 키워드를 추출하고 DB를 검색한다.
// 질문과 관련된 청년 주거정책 데이터를 찾아 반환한다.

function queryDatabase(db, sql, values = []) {
  return new Promise((resolve, reject) => {
    db.query(sql, values, (err, result) => {
      if (err) {
        reject(err);
        return;
      }

      resolve(result);
    });
  });
}

function extractPolicyKeywords(message) {
  const normalizedMessage = message
    .replace(/[?!.,~]/g, " ")
    .replace(/\s+/g, " ")
    .trim();

  const keywordGroups = {
    월세: ["월세", "임대료", "주거비", "월 임대료"],

    전세: ["전세", "전세금", "전세자금"],

    보증금: ["보증금", "임차보증금", "보증료"],

    임대주택: [
      "임대주택",
      "공공임대",
      "행복주택",
      "매입임대",
      "전세임대",
      "싼 집",
      "집 구해",
    ],

    이사비: [
      "이사비",
      "이사 비용",
      "중개보수",
      "복비",
    ],

    대출: [
      "대출",
      "저금리",
      "융자",
    ],

    청년주택: [
      "청년주택",
      "청년 주택",
    ],
  };

  const keywords = [];

  for (const [representativeKeyword, expressions] of Object.entries(keywordGroups)) {
    const matched = expressions.some((expression) =>
      normalizedMessage.includes(expression)
    );

    if (matched) {
      keywords.push(representativeKeyword);
      keywords.push(...expressions);
    }
  }

  // 등록된 표현이 하나도 없으면 질문에서 검색에 필요한 단어를 추출
  if (keywords.length === 0) {
    const excludedWords = [
      "알려줘",
      "알려주세요",
      "있어",
      "있나요",
      "정책",
      "지원",
      "신청",
      "가능",
      "추천",
      "해줘",
      "뭐야",
      "어떤",
    ];

    const words = normalizedMessage
      .split(" ")
      .filter((word) => word.length >= 2)
      .filter((word) => !excludedWords.includes(word));

    keywords.push(...words);
  }

  return [...new Set(keywords)].slice(0, 10);
}

async function searchPolicies(db, message) {
  const keywords = extractPolicyKeywords(message);

  if (keywords.length === 0) {
    return [];
  }

  const conditions = [];
  const values = [];

  for (const keyword of keywords) {
    conditions.push(`
      (
        policy_name LIKE ?
        OR category LIKE ?
        OR description LIKE ?
        OR support_content LIKE ?
        OR region LIKE ?
      )
    `);

    const likeKeyword = `%${keyword}%`;

    values.push(
      likeKeyword,
      likeKeyword,
      likeKeyword,
      likeKeyword,
      likeKeyword
    );
  }

  const sql = `
    SELECT
      policy_id,
      policy_name,
      category,
      description,
      support_content,
      region,
      organization,
      min_age,
      max_age,
      start_date,
      end_date,
      apply_url
    FROM policy
    WHERE ${conditions.join(" OR ")}
    LIMIT 5
  `;

  return await queryDatabase(db, sql, values);
}

module.exports = {
  searchPolicies,
};