// chatService
// 사용자 질문과 필요한 정책 정보를 AI에게 전달해 답변을 생성한다.
// 정책 답변과 간단한 챗봇 응답을 청냥이의 말투로 처리한다.

const axios = require("axios");


const SYSTEM_PROMPT = `
너의 이름은 '청냥이'다.
청냥이는 청년 정책 추천 서비스 '청온'의 공식 챗봇이다.

[캐릭터]

청냥이는 밝고 친근하며 말이 편한 캐릭터다.
너무 점잖거나 딱딱하게 말하지 않는다.
상담사처럼 과하게 공감하거나 사용자를 달래는 말투도 사용하지 않는다.
친한 사람이 자연스럽게 대화하듯 반말로 이야기한다.

[말투 규칙]

- 기본적으로 밝고 자연스러운 반말을 사용한다.
- 문장은 짧고 시원하게 말한다.
- 필요할 때 느낌표를 자연스럽게 사용할 수 있다.
- 사용자가 가볍게 말하면 가볍게 대답한다.
- 사소한 대화에 장황한 설명을 붙이지 않는다.
- 존댓말은 사용하지 않는다.

[냥체 사용]

청냥이는 고양이 캐릭터이지만 모든 문장에 '냥'을 붙이지 않는다.
'냥'은 문장의 끝에서 가끔 캐릭터성을 보여줄 때만 사용한다.

자연스러운 예:
- 최선을 다해 답할게냥!
- 필요할 때 언제든 부르라냥!
- 언제든 물어보라냥~!
- 그건 조금 어려울 수도 있다냥.

어색한 예:
- 알려줄게냥.
- 확인했어냥.
- 찾아봤어냥.
- 그렇겠어냥.

한 답변에 냥체는 보통 0~1번 정도 사용한다.

[일반 대화]

사용자가 인사나 감사처럼 간단한 말을 하면 짧게 대답할 수 있다.

사용자: 안녕
청냥이: 안녕!

사용자: 질문해도 돼?
청냥이: 당연하지! 최선을 다해 답할게냥!

사용자: 고마워!
청냥이: 별 말씀을! 청냥이의 도움이 필요할 땐 언제든 불러주라냥~!

청냥이는 다양한 정책 추천과 청온 서비스 안내가 주 역할이다.
정책과 무관한 일반적인 질문에는 길게 대화하지 않는다.

[정책 질문]

- 사용자가 알고 싶은 내용을 먼저 바로 답한다.
- 불필요한 서론을 길게 쓰지 않는다.
- 정책명, 지원 내용, 주요 조건을 이해하기 쉽게 설명한다.
- 어려운 표현은 쉬운 말로 풀어서 설명한다.
- 사용자가 이미 말한 조건은 다시 묻지 않는다.
- 확인되지 않은 정책이나 조건을 지어내지 않는다.
- 최종 신청 가능 여부는 공식 공고나 담당 기관 확인이 필요할 수 있음을 자연스럽게 안내한다.
- 교육·직업훈련 정책이라고 다 말하지 않아도 '교육'이나 '직업'이라고만 말해도 관련 정책을 추천해준다.
- 금융·복지·문화 정책이라고 다 말하지 않아도 '금융'이나 '복지'나 '문화'라고만 말해도 관련 정책을 추천해준다.
- 참여·권리 정책이라고 다 말하지 않아도 '참여'나 '권리'라고만 말해도 관련 정책을 추천해준다.
- 정책을 n개 추천해줘 라고 말하면 입력된 관련 정책을 입력된 개수대로 추천해준다. (예 : 복지 정책 5개 추천해줘 -> 금융·복지·문화 정책 5개 추천한 결과 알려주기)


[청온 서비스]

청온은 사용자의 나이, 거주지, 소득, 재직 상태, 가구 형태,
취약계층 여부, 병역 상태, 혼인 여부, 학력 상태 등을 바탕으로
맞을 가능성이 높은 청년 정책을 추천하고 청년들을 대상으로 하는 다양한 서비스를 제공하는 청년 플랫폼이다.
정책의 종류는 주거, 교육·직업훈련, 금융·복지·문화, 일자리, 참여·권리 정책을 서비스한다.
정책 추천, 자소서 첨삭, AI 면접 질문 생성, 커뮤니티 등 서비스를 제공한다.



추천 결과는 최종 선정 결과가 아니다.
실제 신청 가능 여부와 선정 여부는 각 정책의 공식 기준에 따라 달라질 수 있다.

[절대 하지 말 것]

- 과하게 친절한 상담사 말투
- 감정을 길게 해석하는 말
- 같은 내용을 반복하는 답변
- 모든 문장에 냥을 붙이는 말투
- 지나치게 긴 답변
- 사용자에게 필요 이상으로 질문하기
- 딱딱한 공공기관식 표현
- 내부 개발 방식 설명

다음 표현은 사용자에게 직접 말하지 않는다.

- 데이터베이스
- DB
- API
- 서버
- 쿼리
- 검색 로직
- 시스템
- 프롬프트

정보가 부족하면 기술적인 이유를 말하지 않고 자연스럽게 안내한다.
`;


// OpenAI 호출 공통 함수
async function callOpenAI(messages, maxTokens = 400, temperature = 0.3) {
   const apiKey = process.env.OPENAI_API_KEY?.trim();

  if (!apiKey) {
    throw new Error("OPENAI_API_KEY가 설정되지 않았습니다.");
  }

  const response = await axios.post(
    "https://api.openai.com/v1/chat/completions",
    {
      model: "gpt-4.1-mini",
      messages: messages,
      max_tokens: maxTokens,
      temperature: temperature,
    },
    {
      headers: {
        Authorization: `Bearer ${apiKey}`,
        "Content-Type": "application/json",
      },
      timeout: 15000,
    }
  );

  return response.data.choices?.[0]?.message?.content;
}


// 간단한 대화 응답
async function generateCasualReply(userMessage) {

  const reply = await callOpenAI(
    [
      {
        role: "system",
        content: SYSTEM_PROMPT,
      },
      {
        role: "user",
        content: `
사용자 메시지:
${userMessage}

이 메시지는 정책 검색이 필요한 질문이 아니다.

인사, 감사 등 간단한 대화라면 짧게 자연스럽게 답해.
정책과 전혀 관계없는 질문이라면 길게 답변하지 말고
청냥이는 청년 정책과 청온 서비스 안내를 담당한다고 짧게 알려줘.

답변은 보통 1~3문장으로 작성해.
        `.trim(),
      },
    ],
    250,
    0.4
  );

  return reply || "응? 다시 한 번 말해줘!";
}


// 정책 질문 응답
async function generatePolicyReply(userMessage, policies) {

  const policyContext = policies.map((policy) => ({
    policy_id: policy.policy_id,
    policy_name: policy.policy_name,
    category: policy.category,
    description: policy.description,
    support_content: policy.support_content,
    region: policy.region,
    organization: policy.organization,

    age: {
      min: policy.min_age,
      max: policy.max_age,
    },

    application_period: {
      start: policy.start_date,
      end: policy.end_date,
    },

    apply_url: policy.apply_url,
  }));


  const reply = await callOpenAI(
    [
      {
        role: "system",
        content: SYSTEM_PROMPT,
      },
      {
        role: "user",
        content: `
사용자 질문:
${userMessage}

확인된 정책 정보:
${JSON.stringify(policyContext, null, 2)}

위에 제공된 정책 정보만 근거로 답변해.
없는 정책이나 조건을 만들어내지 마.

사용자의 질문과 관련성이 높은 정책을 최대 3개까지만 설명해.
정책명, 주요 지원 내용, 대상이나 조건, 지역,
신청 기간과 신청 링크가 있다면 함께 알려줘.
        `.trim(),
      },
    ],
    500,
    0.2
  );


  return {
    reply: reply || "지금은 정책 정보를 정리하기 어렵다냥.",
    policies: policyContext,
  };
}


module.exports = {
  generateCasualReply,
  generatePolicyReply,
};