// intent 
// 일반 대화인지 정책 관련 질문인지 판단 -> 정책 질문일 때만 DB에서 찾아오도록 분류

// 사용자의 질문이 일반 대화인지 정책 관련 질문인지 판단한다.
// 정책 질문일 때만 DB 검색이 실행되도록 요청을 분류한다.

function isPolicyQuestion(message) {
  const text = message.replace(/\s+/g, "").toLowerCase();

  const policyKeywords = [
    "정책",
    "지원",
    "지원금",
    "월세",
    "전세",
    "보증금",
    "주거",
    "주택",
    "임대",
    "임대주택",
    "행복주택",
    "매입임대",
    "전세임대",
    "대출",
    "주거비",
    "이사비",
    "보증료",
    "신청",
    "자격",
    "지원대상",
    "신청조건",
    "소득조건",
    "무주택",
    "교육",
    "직업",
    "금융",
    "복지",
    "문화",
    "일자리",
    "참여"
  ];

  return policyKeywords.some((keyword) => text.includes(keyword));
}

module.exports = {
  isPolicyQuestion,
};