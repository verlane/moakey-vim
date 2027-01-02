[![Android CI](https://github.com/verlane/moakey-vim/actions/workflows/test.yml/badge.svg)](https://github.com/verlane/moakey-vim/actions/workflows/test.yml)

# MoaKey-Vim

삼성 모아키 한국어 키보드의 오픈소스 재구현체 + **Vim 키맵 & 하드웨어 키보드 지원**

> [OpenMoa](https://github.com/AiOO/OpenMoa) (by [Ahn Kiwook](https://github.com/AiOO)) 를 포크하여 기능을 확장한 프로젝트입니다.

---

## 다운로드

[GitHub Releases](https://github.com/verlane/moakey-vim/releases) 에서 APK를 다운로드할 수 있습니다.

> APK 설치 전 기기 설정에서 **알 수 없는 출처 허용**이 필요합니다.

---

## 모아키란?

삼성전자가 개발한 제스처 기반 한글 입력 방식입니다.
자음 키를 누른 채 모음 방향으로 드래그하면 한 글자가 완성됩니다.
예) `ㄱ` + 오른쪽 드래그 → `가`

자세한 동작은 [공식 유튜브 영상](https://www.youtube.com/watch?v=Mcz0sSz1Ky4)을 참조하세요.

---

## 주요 기능

### 원본 기능 (Original)
- 모아키 제스처 입력 (양손/한손/모아키/모아키+)
- 쿼티(두벌식) 키보드
- 숫자패드, 방향키, 기호 패드, 전화번호패드
- 이모지 입력기 (추천 바의 이모지 버튼으로 열기. 양손 모아키·모아키는 키보드의 이모지 키로도 열 수 있음)

### 추가된 기능 (Added in MoaKey-Vim)

| 기능 | Feature | 설명 |
|------|---------|------|
| **Vim 키맵** | Vim Keymap | 외부 키보드에서 Tab 길게 누르기로 Vim 모드 진입. hjkl 방향키, w/b/e 단어 이동 등 |
| **하드웨어 키보드** | Hardware Keyboard | Caps Lock → Ctrl 리매핑, 단축키 커스터마이징 |
| **추천 바** | Suggestion Bar | 키보드 위 한 줄에서 이모지, 자주 쓰는 문구, 클립보드 목록, 되돌리기, 설정을 바로 열기. 최근 복사한 글은 최대 10개까지 옆으로 밀어 골라 붙여넣기 |
| **클립보드 관리** | Clipboard Manager | 복사 히스토리(키보드가 내려가 있어도 기록), URL 미리보기, 핀 고정, 편집. 스페이스 바를 위로 밀어 열기. 민감하다고 표시된 복사와 이미지·파일은 기록하지 않음 |
| **전체 복사** | Copy All | `12/기` 키를 길게 눌러 입력창의 글 전체 복사 |
| **단축어** | Hotstring | 트리거 입력 시 자동으로 텍스트 치환 (예: `ㅇㄴ` → `안녕하세요`). `{날짜}`, `{클립보드}` 사용 가능 |
| **자주 쓰는 문구** | Phrase Panel | 단축어에 등록한 문구를 목록에서 골라 입력. 길게 눌러 수정, 목록에서 바로 추가 |
| **단축키** | Shortcut Keys | 자음·모음·영문·숫자 키 길게 눌러 커스텀 문자·문구 입력 |
| **커서 이동** | Space Cursor | 스페이스 바를 좌우로 밀어 커서 이동 |
| **단어 학습 & 추천** | Word Suggestion | 입력 빈도 기반 한국어/영어 자동완성. 추천 단어를 길게 눌러 수정·삭제·추천 제외 |
| **백스페이스 가속** | Backspace Acceleration | 백스페이스를 누르고 있으면 지우는 속도가 점점 빨라짐 |
| **밀고 멈춰서 ㅑㅕㅛㅠㅒㅖㅢ** | Hold Gesture | 자음 키를 민 채 멈추면 ㅏㅓㅗㅜㅐㅔ가 ㅑㅕㅛㅠㅒㅖ로, ㅡ가 ㅢ로 바뀜 (인식 시간 조절 가능) |
| **제스처 각도 조절** | Gesture Angle | 모음 판정 각도를 직접 조정 |
| **플로팅 인디케이터** | Floating Indicator | 화면 위에 떠 있는 키보드 상태 표시 |
| **키 소리·진동** | Key Feedback | 키 소리 크기(아주 작게~크게)와 종류, 진동 세기 조절 |
| **한손 모드** | One-Handed Mode | 왼손/오른손/가운데 정렬 |
| **설정 백업/복원** | Settings Backup | JSON 형식으로 설정 내보내기·가져오기 |

---

## 설치 방법

### APK 직접 설치 (일반 사용자)

1. [Releases](https://github.com/verlane/moakey-vim/releases) 에서 최신 APK 다운로드
2. 기기 설정 → 앱 → 알 수 없는 출처 허용
3. APK 파일 실행하여 설치
4. 기기 설정 → 일반 관리 → 키보드 목록 및 기본값 → **모아키 Vim** 활성화
5. 키보드 전환 후 사용

### 직접 빌드 (개발자)

```bash
git clone https://github.com/verlane/moakey-vim.git
cd moakey-vim
./gradlew assembleDebug
```

[Android Studio](https://developer.android.com/studio) 설치 후 프로젝트를 열어 빌드할 수도 있습니다.

### Google Play에 새 버전 올리기 (배포자)

올리는 방법은 두 가지입니다. 어느 쪽이든 업로드 키는 먼저 만들어야 합니다.

- **GitHub Actions (권장)**: 처음에 한 번 설정하면 버튼으로 빌드, 서명, 업로드까지 합니다.
- **직접 올리기**: PC에서 빌드하고 서명한 파일을 Play Console에 올립니다.
  JDK 21과 Android SDK가 필요하고, Windows에서는 Git Bash에서 실행합니다.

#### 처음 한 번: 업로드 키 만들기

```bash
keytool -genkeypair -v -keystore moakey-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

- 키 파일은 다른 곳에도 백업하고, 비밀번호는 비밀번호 관리자에 따로 보관합니다.
- 키 파일과 비밀번호는 저장소, 이슈, 채팅에 올리지 않습니다. (`*.jks`는 `.gitignore`에 있습니다)
- 이미 만든 키가 있으면 새로 만들지 않습니다. 다른 키로 서명하면 Play에서 거부합니다.
- 키를 잃어버렸다면 Play Console의 앱 서명 메뉴에서 업로드 키 재설정을 요청합니다.

#### 매번 할 일 (직접 올릴 때)

1. `app/build.gradle`에서 `versionCode`를 1 올리고 `versionName`을 바꿉니다.
   한 번 올린 `versionCode`는 다시 쓸 수 없습니다.

2. 빌드합니다. 유닛 테스트가 통과해야 파일이 만들어집니다.

   ```bash
   ./scripts/build-aab.sh
   ```

3. 서명합니다. 키 파일 위치를 함께 적고, 물어보면 비밀번호를 입력합니다.
   입력한 비밀번호는 화면에 보이지 않습니다.
   `self-signed` 경고는 정상입니다.

   ```bash
   ./scripts/sign-aab.sh build/release/moakey-vim-1.0.14-14-unsigned.aab /c/keys/moakey-upload.jks
   ```

4. `build/release/`에 생긴, 이름에 `unsigned`가 없는 파일을 Play Console의
   **테스트 → 내부 테스트 → 새 버전 만들기**에 올리고 출시 노트를 적어 출시합니다.

#### GitHub Actions로 올리기

아래 설정을 한 번 해 두면 빌드, 서명, 업로드를 GitHub가 대신합니다.

1. [Google Cloud Console](https://console.cloud.google.com/)에서 프로젝트를 만들고
   **Google Play Android Developer API**를 사용 설정합니다.
2. 같은 프로젝트의 **IAM 및 관리자 → 서비스 계정**에서 계정을 만듭니다. Cloud 역할은 주지 않아도 됩니다.
   만든 계정의 **키** 탭에서 JSON 키를 내려받습니다.
3. Play Console의 **사용자 및 권한 → 신규 사용자 초대**에 서비스 계정 이메일을 넣고,
   이 앱에만 테스트 트랙 출시 권한을 줍니다. 프로덕션 출시 권한은 주지 않습니다.
4. GitHub 저장소의 **Settings → Environments**에서 `google-play`를 만들고,
   **Deployment branches and tags**를 `main`만 허용하도록 바꿉니다.
5. 그 환경의 **Environment secrets**에 세 값을 넣습니다.

   | 이름 | 값 |
   |---|---|
   | `UPLOAD_KEYSTORE_BASE64` | `base64 -w0 moakey-upload.jks`의 출력 (macOS는 `base64 -i moakey-upload.jks`) |
   | `UPLOAD_KEYSTORE_PASSWORD` | 업로드 키 비밀번호 |
   | `PLAY_SERVICE_ACCOUNT_JSON` | 내려받은 JSON 파일의 내용 전체 |

   넣은 뒤 JSON 파일은 PC에서 지웁니다. 필요하면 새 키를 만들 수 있습니다.

올릴 때는 이렇게 합니다. 업로드에는 [fastlane](https://fastlane.tools/)을 씁니다.

1. `versionCode`를 올리고, 출시 노트를 `fastlane/metadata/android/ko-KR/changelogs/<versionCode>.txt`에
   500자 안으로 적습니다.
2. 두 파일을 main에 합친 뒤 **Actions → Play 내부 테스트 업로드 → Run workflow**를 누릅니다.

- `draft`: 초안으로 올립니다. Play Console에서 확인하고 출시합니다.
- `completed`: 테스터에게 바로 출시합니다. Play Console에서 앱이 아직 초안 상태면 쓸 수 없습니다.

#### 자주 나오는 메시지

| 메시지 | 할 일 |
|---|---|
| 가독화 파일이 없습니다 (경고) | 난독화를 쓰지 않으므로 무시합니다 |
| 이미 사용된 버전 코드 | `versionCode`를 올리고 다시 빌드, 서명합니다 |
| 서명되지 않음 | `unsigned`가 붙은 파일을 올린 것입니다. 서명한 파일을 올립니다 |
| The caller does not have permission (Actions) | 서비스 계정에 준 Play Console 권한을 확인합니다 |
| 잘못된 키로 서명됨 | 처음 올릴 때 쓴 업로드 키로 다시 서명합니다 |

APK로 설치한 앱과 Play 버전은 서명이 달라 덮어 설치할 수 없습니다.
설정을 내보낸 뒤 기존 앱을 삭제하고 설치합니다.

---

## 특허에 대하여

삼성전자의 모아키 입력 방식은 [터치 디바이스에서 문자 입력 방법 및 장치](https://doi.org/10.8080/1020110078022)라는
특허로 등록되어 보호되고 있습니다. 이 저장소를 공개하는 행위와 저장소에
[MIT 라이선스](LICENSE.md)를 적용하는 행위는 명시적으로든 암시적으로든 특허의
실시권을 가지지 않은 자의 특허 실시가 가능함을 의미하지 않습니다. 코드를
빌드하여 사용하실 분은 **개인의 책임 하에 [특허법](https://www.law.go.kr/%EB%B2%95%EB%A0%B9/%ED%8A%B9%ED%97%88%EB%B2%95)을 반드시 준수**해주시기 바랍니다.

---

## 기여

이슈와 PR은 언제나 환영합니다.
버그 리포트, 기능 제안, 코드 기여 모두 가능합니다.

---

## 오픈소스 라이선스

이 프로젝트는 다음 오픈소스를 포함합니다:

- [OpenMoa](https://github.com/AiOO/OpenMoa) — MIT License, Copyright (c) 2022 Ahn Kiwook
- [HangulParser](https://github.com/kimkevin/HangulParser) — MIT License

---

## 저작권

```
Copyright (c) 2022 Ahn Kiwook (original work — https://github.com/AiOO/OpenMoa)
Copyright (c) 2026 Songbum Bae (modifications)
```

MIT License — 자세한 내용은 [LICENSE.md](LICENSE.md)를 참조하세요.
