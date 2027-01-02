#!/usr/bin/env bash
# Google Play에 올릴 AAB를 빌드한다. 서명은 sign-aab.sh로 따로 한다.
#   사용법: ./scripts/build-aab.sh [Gradle 추가 옵션...]
#   결과:   build/release/moakey-vim-<버전>-<버전 코드>-unsigned.aab
set -euo pipefail
cd "$(dirname "$0")/.."

# 한글 이름의 테스트가 있어 UTF-8이 아니면 빌드가 실패한다
export LC_ALL=C.UTF-8 LANG=C.UTF-8

if [ -z "${ANDROID_HOME:-}" ] && [ ! -f local.properties ]; then
  echo "Android SDK를 찾을 수 없어요. ANDROID_HOME을 설정하거나 Android Studio로 프로젝트를 한 번 열어 주세요." >&2
  exit 1
fi

version_name=$(sed -nE 's/^[[:space:]]*versionName = "([^"]+)".*/\1/p' app/build.gradle)
version_code=$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+).*/\1/p' app/build.gradle)
if [ -z "$version_name" ] || [ -z "$version_code" ]; then
  echo "app/build.gradle에서 versionName 또는 versionCode를 읽지 못했어요." >&2
  exit 1
fi
echo "버전 $version_name (버전 코드 $version_code) 빌드를 시작합니다."

# 키 설정이 있어도 서명하지 않은 파일을 만들어 sign-aab.sh 한 곳에서만 서명한다
./gradlew testDebugUnitTest bundleRelease -PunsignedRelease "$@"

output="build/release/moakey-vim-$version_name-$version_code-unsigned.aab"
mkdir -p build/release
cp app/build/outputs/bundle/release/app-release.aab "$output"

echo
echo "빌드 완료: $output"
echo "다음 단계: ./scripts/sign-aab.sh $output"
