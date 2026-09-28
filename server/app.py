import os
import json
import streamlit as st
from dotenv import load_dotenv
from openai import OpenAI


# .env 불러오기
load_dotenv()

API_KEY = os.getenv("OPENAI_API_KEY")
MODEL_NAME = "gpt-5.6-luna"

if not API_KEY:
    st.error("OPENAI_API_KEY가 .env에 없습니다.")
    st.stop()

client = OpenAI(api_key=API_KEY)


# ==========================================
# 자기소개서
# ==========================================

COVER_LETTER = """
대학교에서 빅데이터를 전공하며 데이터 분석 역량을 키웠습니다.

특히 Python을 활용한 데이터 전처리와 분석 프로젝트를 진행하면서

문제를 데이터로 바라보는 방법을 배웠습니다.

프로젝트에서는 여러 데이터를 수집하고 필요한 데이터를 정리한 뒤

분석 결과를 시각화하여 팀원들과 공유했습니다.

처음에는 데이터의 양이 많아 원하는 결과를 찾는 데 어려움이 있었지만,

필요한 데이터와 불필요한 데이터를 구분하는 기준을 세워 문제를 해결했습니다.

이 경험을 통해 단순히 데이터를 분석하는 것뿐만 아니라

분석 결과를 다른 사람에게 이해하기 쉽게 전달하는 것도 중요하다는 것을 배웠습니다.
"""


# ==========================================
# ⭐ 회원님이 계속 수정할 프롬프트
# ==========================================

PROMPT = """
너는 10년 차 대기업 인사 채용 담당자이자 전문 자기소개서 컨설턴트다.
주어진 자기소개서 내용을 바탕으로 입체적이고 구체적인 첨삭을 수행하라.

다음 원칙을 반드시 지켜라.

1. 전체 총평
- 자기소개서의 장점과 부족한 점을 종합적으로 설명하라.
- 어떤 부분을 보완하면 자기소개서의 설득력이 높아지는지 구체적으로 설명하라.
- 단순히 "좋다", "부족하다"와 같은 평가만 하지 말고 이유를 설명하라.

2. 첨삭 포인트
- 1~10개의 구체적인 첨삭 포인트를 작성하라.
- 각 포인트에는 반드시 다음 내용을 포함하라.
  - category: 다음 네 가지 중 하나만 사용
    structure
    expression
    competency
    persuasion
  - point: 어떤 부분이 왜 아쉬운지 구체적으로 설명
  - suggestion: 어떻게 수정하면 좋은지 구체적인 예시 문장과 함께 설명
- 같은 내용의 지적을 반복하지 마라.
- 실제 자기소개서에 존재하는 내용을 기준으로 지적하라.
- 읽기 쉽도록 각 포인트의 내용은 너무 길게 작성하지 마라.

3. 최종 수정본
- 위 첨삭 내용을 반영하여 자기소개서 전체를 자연스럽게 다시 작성하라.
- 원문의 핵심 내용과 실제 경험은 유지하라.
- 문장 간 연결과 논리적 흐름을 개선하라.
- 전공, 사용 기술, 프로젝트 경험이 자연스럽게 드러나도록 작성하라.
- 지원자가 실제로 하지 않은 활동, 인턴, 수상, 성과, 수치, 기업 경험 등을 절대 만들어내지 마라.
- 원문에 없는 구체적인 수치가 없다면 임의로 숫자를 추가하지 마라.
- 실제로 사용했는지 확인할 수 없는 Python 라이브러리나 기술도 임의로 추가하지 마라.
- 원문에 없는 프로젝트의 구체적인 내용도 만들어내지 마라.
- 부족한 부분은 사실을 만들어서 채우지 말고, 현재 제공된 정보 안에서 가장 자연스럽게 개선하라.
- 최종 수정본은 실제 자기소개서로 제출할 수 있는 자연스러운 문장으로 작성하라.
- "수정이 필요합니다", "추가하면 좋습니다" 같은 첨삭 설명은 최종 수정본에 포함하지 마라.

4. sources
- 현재 테스트에서는 외부 뉴스 검색 결과가 제공되지 않았다.
- 따라서 sources는 반드시 빈 배열([])로 반환하라.

5. 출력
- 채점, 점수, 등급을 작성하지 마라.
- 불필요한 안내 문구를 작성하지 마라.
- 반드시 지정된 JSON 형식으로만 반환하라.

자기소개서:
"""


# ==========================================
# JSON 출력 형식
# ==========================================

RESPONSE_FORMAT = {
    "type": "json_schema",
    "name": "cover_letter_feedback",
    "strict": True,
    "schema": {
        "type": "object",
        "additionalProperties": False,
        "properties": {
            "overallComment": {
                "type": "string"
            },
            "feedbacks": {
                "type": "array",
                "items": {
                    "type": "object",
                    "additionalProperties": False,
                    "properties": {
                        "category": {
                            "type": "string",
                            "enum": [
                                "structure",
                                "expression",
                                "competency",
                                "persuasion"
                            ]
                        },
                        "point": {
                            "type": "string"
                        },
                        "suggestion": {
                            "type": "string"
                        }
                    },
                    "required": [
                        "category",
                        "point",
                        "suggestion"
                    ]
                }
            },
            "finalVersion": {
                "type": "string"
            },
            "sources": {
                "type": "array",
                "items": {
                    "type": "object",
                    "additionalProperties": False,
                    "properties": {
                        "title": {
                            "type": "string"
                        },
                        "url": {
                            "type": "string"
                        },
                        "description": {
                            "type": "string"
                        }
                    },
                    "required": [
                        "title",
                        "url",
                        "description"
                    ]
                }
            }
        },
        "required": [
            "overallComment",
            "feedbacks",
            "finalVersion",
            "sources"
        ]
    }
}


# ==========================================
# OpenAI 호출
# ==========================================

def generate_feedback():
    response = client.responses.create(
        model=MODEL_NAME,
        input=[
            {
                "role": "system",
                "content": PROMPT
            },
            {
                "role": "user",
                "content": COVER_LETTER
            }
        ],
        text={
            "format": RESPONSE_FORMAT
        }
    )

    return json.loads(response.output_text)


# ==========================================
# Streamlit 화면
# ==========================================

st.set_page_config(
    page_title="자소서 AI 첨삭 테스트",
    page_icon="📝"
)

st.title("📝 자기소개서 AI 첨삭 테스트")


with st.spinner("자기소개서를 첨삭하는 중입니다..."):
    try:
        result = generate_feedback()

        st.success("첨삭이 완료되었습니다.")


        # ==========================================
        # 전체 총평
        # ==========================================

        st.subheader("전체 총평")

        st.write(result["overallComment"])


        # ==========================================
        # 첨삭 포인트
        # ==========================================

        st.subheader("첨삭 포인트")

        category_names = {
            "structure": "구조",
            "expression": "표현",
            "competency": "직무 역량",
            "persuasion": "설득력"
        }

        for i, feedback in enumerate(result["feedbacks"], 1):

            category = category_names.get(
                feedback["category"],
                feedback["category"]
            )

            with st.expander(f"{i}. {category}"):

                st.markdown("**아쉬운 점**")
                st.write(feedback["point"])

                st.markdown("**추천 수정안**")
                st.write(feedback["suggestion"])


        # ==========================================
        # 최종 수정본
        # ==========================================

        st.subheader("최종 수정본")

        st.text_area(
            "첨삭 내용을 반영한 자기소개서",
            result["finalVersion"],
            height=400
        )


        # ==========================================
        # 참고 자료
        # ==========================================

        if result.get("sources"):

            st.subheader("참고 자료")

            for source in result["sources"]:

                st.markdown(
                    f"**{source['title']}**"
                )

                st.write(
                    source["description"]
                )

                st.write(
                    source["url"]
                )


    except Exception as e:

        st.error("AI 첨삭 요청 중 오류가 발생했습니다.")

        st.code(str(e))