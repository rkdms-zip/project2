# Google 회원가입

일반회원은 `auth_provider=local`, Google 회원은 `auth_provider=google`로 구분한다.
`users_id`와 기존 찜/게시글 외래키는 유지한다. 같은 이메일의 일반/Google 계정은 별개다.
Google 회원의 식별자는 검증된 ID 토큰의 `sub`이며 이메일로 계정을 연결하지 않는다.

## 설정

Android `local.properties`의 `GOOGLE_WEB_CLIENT_ID`와 서버 `.env`의
`GOOGLE_WEB_CLIENT_ID`에는 동일한 웹 OAuth 클라이언트 ID를 설정한다.
Google Cloud에는 Android 패키지 `com.example.cheongon`과 사용하는 서명 인증서의
SHA-1을 등록한 Android OAuth 클라이언트도 필요하다.

기본 이용약관과 회원가입 개인정보 수집·이용 동의문은 `signup-terms.js`에 포함되어 있다.
`GET /api/auth/signup-terms`가 본문과 버전을 반환하고 앱은 스크롤 가능한 대화상자로 표시한다.
외부 약관 URL이나 별도의 약관 환경 변수는 필요하지 않다.
본문을 변경할 때 `terms_version`도 갱신한다. 가입 API는 표시된 버전과 동의 여부를 검증한다.
동의문에는 회원가입 정보의 수집 목적, 항목, 보유 기간, 동의 거부 권리와 가입 제한을 안내한다.
이 문서는 회원가입 동의 범위이며 서비스 전체의 개인정보 처리방침을 대체하지 않는다.
운영 시 실제 개인정보 보관·삭제 절차와 문구가 일치하도록 관리한다.
참고: https://law.go.kr/LSW/lsLinkCommonInfo.do?chrClsCd=010202&lsJoLnkSeq=1020398563

## DB 반영

`node migrate-google-auth.js`로 변경 SQL을 확인하고
`node migrate-google-auth.js --apply`로 적용한다. 재실행 시 이미 있는 컬럼/인덱스는 유지한다.
DB 접속은 `DB_HOST`, `DB_USER`, `DB_PASSWORD`, `DB_NAME`을 지원한다.
이번 작업에서는 로컬 DB에 적용했다. 다른 DB에는 서버 배포 전에 적용해야 한다.

과거 구현은 Google `sub`와 가입 경로를 저장하지 않았다. 기존 행은 `local`로 유지한다.
따라서 과거 자동 생성 Google 계정은 새 방식의 기존 Google 회원으로 식별되지 않는다.
기존 데이터를 계승해야 하는 계정은 별도의 본인 확인 후 정확한 `sub`에 연결해야 한다.
이메일 또는 `google_` 이름만으로 계정을 변환하면 안 된다.

## 흐름

1. `POST /api/auth/social`: `{provider:"google", id_token}`. Google 검증 후
   `(auth_provider, provider_subject)` 조회. 기존은 `user`, 신규는 `signup_required:true` 반환.
   신규 조회/가입 취소 시 INSERT는 없다.
2. 앱은 신규 사용자에게 닉네임과 필수 이용약관/개인정보 동의 화면을 표시한다.
3. `POST /api/auth/social/complete`: 토큰, 닉네임, boolean 동의 2개, 약관 버전을 전송한다.
   서버는 토큰을 다시 검증하고 하나의 INSERT로 사용자와 동의 시각/버전을 저장한다.
4. 성공 응답을 받은 뒤에만 앱 로그인 정보를 저장하고 메인으로 이동한다.

닉네임은 한글/영문/숫자/밑줄 2~20자다. 닉네임 중복은 허용하며 내부 로그인 이름과 분리한다.
인증 토큰이 만료되면 계정 선택부터 다시 진행한다.
검증 우회를 방지하기 위해 기존 `/api/auth/mock`는 410을 반환한다.

## 검증

`node --test google-auth.test.js`

`node --test signup-consent.test.js`

일반 회원가입(`/signup`)에도 같은 필수 동의 검증을 적용하고 사용자 생성 시 동의 기록을 저장한다.
두 가입 화면은 `SignupConsent`를 공유한다. 약관 로딩 전, 미동의, 일부 동의 상태에서는
가입 버튼이 비활성화된다. 약관 버전이 변경되면 기존 체크를 해제하고 다시 동의를 받는다.

실제 기기에서는 신규 계정 선택 → 뒤로가기(DB 행 증가 없음) → 다시 선택 → 닉네임/약관
→ 가입 완료 → 메인 → 로그아웃 → 같은 계정 선택(가입 화면 없이 메인)을 확인한다.
일반회원과 이메일이 같은 Google 계정도 일반회원 세션으로 로그인되면 안 된다.

공식 토큰 검증 안내: https://developers.google.com/identity/sign-in/android/backend-auth
