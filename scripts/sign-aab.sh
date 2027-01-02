#!/usr/bin/env bash
# build-aab.sh가 만든 AAB를 업로드 키로 서명한다. 비밀번호는 실행 중에 직접 입력한다.
#   사용법: ./scripts/sign-aab.sh <서명할.aab> [키 파일]
#   키 파일을 생략하면 MOAKEY_UPLOAD_STORE_FILE, 그것도 없으면 moakey-upload.jks를 쓴다.
#   키 별칭이 upload가 아니면 MOAKEY_UPLOAD_KEY_ALIAS로 지정한다.
set -euo pipefail

if [ $# -lt 1 ] || [ $# -gt 2 ]; then
  echo "사용법: $0 <서명할.aab> [키 파일]" >&2
  exit 1
fi
input=$1
keystore=${2:-${MOAKEY_UPLOAD_STORE_FILE:-moakey-upload.jks}}
key_alias=${MOAKEY_UPLOAD_KEY_ALIAS:-upload}

[ -f "$input" ] || { echo "AAB 파일이 없어요: $input" >&2; exit 1; }
[ -f "$keystore" ] || { echo "키 파일이 없어요: $keystore" >&2; exit 1; }
case $input in
  *-unsigned.aab) output=${input%-unsigned.aab}.aab ;;
  *) echo "이름이 -unsigned.aab로 끝나는 파일만 서명할 수 있어요: $input" >&2; exit 1 ;;
esac

# PATH에 없으면 JAVA_HOME에서 찾는다
jarsigner=jarsigner
if ! command -v jarsigner > /dev/null; then
  jarsigner="${JAVA_HOME:-}/bin/jarsigner"
  if ! command -v "$jarsigner" > /dev/null; then
    echo "jarsigner를 찾을 수 없어요. JDK를 설치하거나 JAVA_HOME을 설정해 주세요." >&2
    exit 1
  fi
fi

# 실패했을 때 서명이 덜 된 파일이 완성본처럼 남지 않도록 임시 이름으로 만든다
temporary="$output.tmp"
trap 'rm -f "$temporary"' EXIT
"$jarsigner" -keystore "$keystore" -sigalg SHA256withRSA -digestalg SHA-256 \
  -signedjar "$temporary" "$input" "$key_alias"
"$jarsigner" -J-Duser.language=en -verify "$temporary" | grep -q "jar verified" || {
  echo "서명을 확인하지 못했어요." >&2
  exit 1
}
mv -f "$temporary" "$output"

echo
echo "서명 완료: $output"
echo "이 파일을 Play Console에 올리세요."
