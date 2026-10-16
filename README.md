
| 구분 | 기술 |
| --- | --- |
| Android | Java, XML, Android Studio |
| API 통신 | Retrofit, Gson |
| 서버 | JavaScript, Node.js, Express |
| 데이터베이스 | MySQL |
| AI 연동 | OpenAI API |
| 인증 | Google Identity, Google Auth Library |
| 테스트 결제 | Toss Payments |
| 협업 및 버전 관리 | Git, GitHub |

## 시스템 구성

```text
Android 앱
Java · XML · Retrofit
          │
          │ HTTP API
          ▼
Node.js · Express
          ├── 회원 · 사용자 조건 · 정책 추천
          ├── 북마크 · 커뮤니티 · 알림
          ├── 정책 챗봇 · 자기소개서 첨삭 · 면접 질문
          └── 이용권 · 테스트 결제
          │
          ├── MySQL
          ├── Google 인증
          ├── OpenAI API
          └── Toss Payments
```

## 프로젝트 구조

```text
project2/
├── android/              # Android 애플리케이션
│   └── app/src/main/
│       ├── java/         # 화면 및 기능별 Java 코드
│       └── res/          # 레이아웃, 이미지, 문자열 등 리소스
├── server/               # Node.js·Express API 서버
│   ├── server.js         # 서버 진입점 및 주요 API
│   ├── db.js             # MySQL 연결
│   ├── chatbot/          # 질문 의도 분석, 정책 검색, 대화 처리
│   ├── google-auth.js    # Google 인증
│   ├── notifications.js  # 알림 처리
│   ├── edit.js           # 자기소개서 첨삭
│   ├── interview.js      # 면접 질문 생성
│   ├── jobtool-access.js # 취업 도구 이용 권한
│   └── toss-payments.js  # 테스트 결제 처리
├── backend/              # DB 스키마·정책 데이터·추천 관련 자료
├── front/                # UI 가이드 및 이미지 자료
├── 화면/                  # 웹 화면 및 관련 코드
└── 아이콘/                # UI 아이콘
```

## 개발 환경 및 실행

Android 앱과 API 서버를 각각 실행합니다. 데이터베이스와 외부 서비스 설정이 필요합니다.

### 1. 저장소 가져오기

```bash
git clone https://github.com/rkdms-zip/project2.git
cd project2
```

### 2. 데이터베이스 준비

- MySQL에 개발용 데이터베이스를 준비합니다.
- `backend/`의 SQL 및 정책 데이터 자료를 참고해 필요한 테이블과 데이터를 구성합니다.
- 데이터 파일은 시점별 수정본이 함께 있으므로, 서버에서 사용하는 스키마와 대조해 적용합니다.

## 개발 및 개선 방향

- 다양한 사용자 조건 조합에 대한 정책 추천 검증
- 로그인·이용권·결제 흐름의 인증 처리와 예외 상황 개선
- 중복 결제 요청, 취소, 네트워크 실패 시나리오 검증
- 공통 UI 재사용 및 화면과 데이터 처리 로직의 분리
- 실제 기기에서 주요 서비스 흐름의 통합 테스트

## 이용 안내

- 정책 추천 점수는 참고용 적합도이며, 실제 신청 자격·기간·선정 기준은 해당 기관의 공식 공고를 확인해야 합니다.
- AI 응답과 첨삭 결과는 참고 자료로 활용하며, 정책의 최신 내용은 공식 정보를 기준으로 확인합니다.
