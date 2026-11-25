# 듀오니홍고 APK 초간단 만들기 가이드 (최신 350문제 · 24종 상점 반영)

## 방법 1 (가장 빠름 · 2분): 온라인 변환 사이트 사용
1. 압축을 푼 폴더 맨 바깥에 있는 `index.html` 파일을 찾습니다.
2. https://www.webintoapp.com/html-to-app 에 접속해 `index.html`을 올리고 `Make App`을 누릅니다.
3. 내려받은 파일 안의 `.apk`를 휴대폰으로 옮겨 설치합니다.

## 방법 2 (완전 무료 · Android Studio 설치 없음): GitHub 자동 빌드
1. GitHub(https://github.com)에서 새 저장소(New Repository)를 하나 만듭니다.
2. 압축을 푼 폴더 안의 모든 파일(`.github` 폴더 포함)을 그대로 업로드합니다.
3. 상단 **Actions** 탭을 누르면 약 2분 뒤 자동으로 `Build DuoNihongo APK` 작업이 완료되고, 아래 **Artifacts**에서 **`duonihongo-apk`**를 바로 내려받을 수 있습니다.

## 방법 3: Android Studio에서 직접 빌드
- Android Studio에서 이 폴더를 `Open` → 상단 `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)` 클릭.
