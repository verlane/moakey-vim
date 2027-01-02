#!/usr/bin/env python3
"""서명한 AAB를 Google Play 내부 테스트 트랙에 올린다.

사용법: upload_play.py <서명한.aab>

환경 변수
  PLAY_SERVICE_ACCOUNT_JSON  서비스 계정 키(JSON) 내용
  PLAY_RELEASE_STATUS        draft(기본값, 콘솔에서 직접 출시) 또는 completed(바로 출시)
  PLAY_RELEASE_NOTES         한국어 출시 노트 (선택)
"""
import json
import os
import sys

from google.auth.exceptions import GoogleAuthError
from google.auth.transport.requests import AuthorizedSession
from google.oauth2 import service_account
from requests import RequestException

PACKAGE_NAME = "dev.bsb.moakeyvim"
TRACK = "internal"
API_ROOT = "https://androidpublisher.googleapis.com"
SCOPE = "https://www.googleapis.com/auth/androidpublisher"
MAX_NOTES_LENGTH = 500
TIMEOUT_SECONDS = 300


def call(session, method, url, **kwargs):
    response = session.request(method, url, timeout=TIMEOUT_SECONDS, **kwargs)
    if response.ok:
        return response.json()
    try:
        message = response.json()["error"]["message"]
    except (ValueError, KeyError, TypeError):
        message = response.text[:500]
    if "draft app" in message:
        message += "\n앱이 아직 초안 상태예요. 출시 상태를 draft로 바꿔 다시 실행하세요."
    sys.exit(f"Google Play 오류 ({response.status_code}): {message}")


def main():
    if len(sys.argv) != 2:
        sys.exit(f"사용법: {sys.argv[0]} <서명한.aab>")
    status = os.environ.get("PLAY_RELEASE_STATUS") or "draft"
    if status not in ("draft", "completed"):
        sys.exit(f"출시 상태는 draft 또는 completed여야 해요: {status}")
    notes = os.environ.get("PLAY_RELEASE_NOTES", "").strip()
    if len(notes) > MAX_NOTES_LENGTH:
        sys.exit(f"출시 노트는 {MAX_NOTES_LENGTH}자까지예요. (지금 {len(notes)}자)")
    try:
        account = json.loads(os.environ.get("PLAY_SERVICE_ACCOUNT_JSON", ""))
        credentials = service_account.Credentials.from_service_account_info(account, scopes=[SCOPE])
    except (ValueError, GoogleAuthError):
        # 키 내용이 로그에 남지 않도록 원래 오류는 출력하지 않는다
        sys.exit("PLAY_SERVICE_ACCOUNT_JSON이 올바른 서비스 계정 키가 아니에요.")
    with open(sys.argv[1], "rb") as file:
        bundle = file.read()

    session = AuthorizedSession(credentials)
    app = f"androidpublisher/v3/applications/{PACKAGE_NAME}"
    edit_id = call(session, "POST", f"{API_ROOT}/{app}/edits", json={})["id"]
    edit = f"{app}/edits/{edit_id}"

    uploaded = call(
        session, "POST", f"{API_ROOT}/upload/{edit}/bundles",
        params={"uploadType": "media"},
        headers={"Content-Type": "application/octet-stream"},
        data=bundle,
    )
    version_code = str(uploaded["versionCode"])

    release = {"versionCodes": [version_code], "status": status}
    if notes:
        release["releaseNotes"] = [{"language": "ko-KR", "text": notes}]
    releases = [release]
    if status == "draft":
        # 트랙은 통째로 바뀌므로, 테스터가 쓰고 있는 버전이 내려가지 않게 함께 보낸다
        current = call(session, "GET", f"{API_ROOT}/{edit}/tracks/{TRACK}")
        releases += [r for r in current.get("releases", []) if r.get("status") != "draft"]
    call(session, "PUT", f"{API_ROOT}/{edit}/tracks/{TRACK}",
         json={"track": TRACK, "releases": releases})
    call(session, "POST", f"{API_ROOT}/{edit}:commit")

    print(f"버전 코드 {version_code}을(를) 내부 테스트에 올렸어요. (상태: {status})")
    if status == "draft":
        print("Play Console의 내부 테스트에서 초안을 확인하고 출시하세요.")


if __name__ == "__main__":
    try:
        main()
    except (GoogleAuthError, RequestException) as error:
        sys.exit(f"Google에 연결하지 못했어요: {error}")
