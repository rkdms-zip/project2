# 면접 질문 생성 설정

Android 햄버거 메뉴의 면접 질문 생성에서 이용합니다. 기존 `loginInfo.isLoggedIn`이 false면
`로그인 후 이용해주세요` 스낵바만 표시하며 로그인 화면으로 이동하거나 생성 요청을 보내지 않습니다.
로그인 토큰 발급·서버 인증과 네이버 소셜 로그인은 이번 구현에 포함하지 않았습니다.
현재 엔드포인트는 개발용이며 공개 배포 전에 서버 인증을 추가해야 합니다.

## 서버 환경변수

기존 `server/.env`에 아래 항목을 설정하세요. 다른 설정은 유지하세요. 실제 키를 소스나 채팅에 넣지 마세요.

```dotenv
NAVER_CLIENT_ID=발급받은_Client_ID
NAVER_CLIENT_SECRET=발급받은_Client_Secret
OPENAI_API_KEY=OpenAI에서_발급받은_키
OPENAI_MODEL=gpt-4.1-mini
```

면접 기능은 `OPENAI_API_KEY`만 사용합니다. Responses API로 검색어와 질문을 생성하며 `store: false`로 요청합니다.
기존 자소서 API에 하드코딩된 키는 이 기능에서 읽지 않습니다.
모델은 계정에서 사용 가능한 텍스트·구조화 출력 모델로 변경할 수 있습니다.
설정 후 서버 디렉터리에서 `npm start`로 재시작하세요.

네이버 개발자센터 앱의 사용 API에 **검색**을 활성화해야 합니다. 로그인 API는 필요하지 않습니다.
뉴스는 선택적인 참고 자료입니다. 검색 실패 시 입력 정보만으로 생성하며 결과에 검색 실패·대체 안내를 표시하지 않습니다.
OpenAI 키가 없거나 유효하지 않으면 질문 생성은 설정 오류로 종료합니다.

## 동작

- `POST /api/interview/questions`: `jobRole`, `careerLevel`, `requiredCompetencies`, `coverLetter`, `companyIndustry`(선택).
- 필수값과 입력 길이는 Android와 서버 양쪽에서 검사합니다.
- OpenAI가 지원 직무·역량·산업을 검색어로 정리합니다. 자소서 원문은 검색 API로 전달하지 않습니다.
- 네이버에서 최근 30일 뉴스의 제목·요약·날짜·원문 링크를 수집합니다.
- 뉴스 전문, 기업 홈페이지는 크롤링하지 않습니다. 회사명만으로 기업 사실을 생성하지 않습니다.
- 직무(role), 역량(competency), 경험(experience) 세 분류로 1~20문항을 생성합니다. 고정 비율은 없습니다.
- 1~20문항 범위, 분류, 동일 질문 중복, 참고한 뉴스의 실제 출처 ID를 서버에서 확인합니다.
- 결과에는 번호·분류·질문만 표시합니다. 뉴스는 직무 상황과 역량 질문의 참고 자료로 사용하며 별도 뉴스·기업 질문은 생성하지 않습니다. 출처 연결은 서버 응답에 보존하지만 앱에서는 표시하지 않습니다.
- 입력은 이 기능에서 DB에 저장하거나 로그에 남기지 않습니다. AI 생성을 위해 입력 정보는 OpenAI에 전달됩니다.
- 앱에서 생성 중 중복 클릭을 막고, 화면 종료·로그아웃 시 요청을 취소합니다. 화면 회전 중 요청은 취소되며 입력은 유지됩니다.
- 서버는 프로세스당 동시 생성 2개로 제한합니다. 이는 사용자 인증이나 사용자별 사용량 제한을 대신하지 않습니다.

## 검증

```sh
node --test interview.test.js
node --check interview.js
```

실제 확인: 로그아웃 상태에서 메뉴 탭 → 스낵바만 표시 / 로그인 후 필수값 검사 /
네이버·OpenAI 키 설정 후 최대 20개 질문 생성 / 검색 실패 시 안내 없이 입력 기반 질문 생성 /
생성 중 로그아웃·화면 종료·화면 회전 확인.

공식 문서:
- https://developers.naver.com/docs/serviceapi/search/news/news.md
- https://developers.openai.com/api/docs/guides/structured-outputs
- https://developers.openai.com/api/docs/models/gpt-4.1-mini
