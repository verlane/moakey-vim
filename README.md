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

### Google Play용 AAB 빌드 (배포자)

1. 업로드 키를 한 번만 만듭니다. 키 파일과 비밀번호는 저장소에 올리지 말고 안전한 곳에 백업하세요.

   ```bash
   keytool -genkeypair -v -keystore moakey-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
   ```

2. 프로젝트 최상위 폴더에 `keystore.properties`를 만듭니다. Windows에서도 경로 구분은 `/`로 씁니다.

   ```properties
   storeFile=C:/keys/moakey-upload.jks
   storePassword=비밀번호
   keyAlias=upload
   keyPassword=비밀번호
   ```

   파일 대신 환경 변수 `MOAKEY_UPLOAD_STORE_FILE`, `MOAKEY_UPLOAD_STORE_PASSWORD`,
   `MOAKEY_UPLOAD_KEY_ALIAS`, `MOAKEY_UPLOAD_KEY_PASSWORD`를 써도 됩니다.

3. 빌드합니다. 결과 파일은 `app/build/outputs/bundle/release/app-release.aab`입니다.

   ```bash
   ./gradlew bundleRelease
   ```

Play에 새로 올릴 때마다 `app/build.gradle`의 `versionCode`를 이전보다 큰 값으로 올려야 합니다.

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
