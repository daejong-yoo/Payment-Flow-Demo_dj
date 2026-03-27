# Payment Flow Demo

실제 NFC 연동 없이도 **결제 상태 처리/운영 안정성**을 보여주기 위한 Android 데모 앱입니다.  
핵심은 "결제가 어떻게 성공하느냐"보다, **실패/취소/타임아웃/재시도/복원**을 어떻게 다루는지입니다.

## 프로젝트 개요

- 앱 이름: `One Click Payment Demo`
- 패키지: `com.djyoo.payment_flow`
- 아키텍처: `MVVM + UseCase + Repository`
- UI: `XML + Fragment (Single Activity)`

## 기술 스택

- Kotlin
- Android ViewModel + StateFlow
- Coroutines
- Room (Local DB)
- Hilt (DI)
- Navigation Component (Fragment)
- Timber (로깅)
- Fake Remote Data Source (결제 결과 시뮬레이션)

## 주요 기능

1. 결제 상태 머신
   - `Idle`, `Ready`, `Processing`, `Success`, `Fail`, `Cancelled`, `Timeout`
2. 중복 요청 방지
   - `Processing` 상태에서 추가 결제 요청 차단
3. 네트워크/서버 예외 처리 시뮬레이션
   - timeout, network disconnected, server error, unknown error
4. 실패 재시도
   - 실패/타임아웃 시 동일 요청 재실행
5. 최근 결제 이력 저장
   - Room에 상태/시간/금액/사유/재시도 횟수 저장
6. 앱 재실행 상태 복원
   - 마지막 결제 결과 복원
   - 처리 중 종료 케이스는 `Interrupted` 실패로 복원
7. 로그 화면
   - 요청 시각, 상태 변경 이벤트, 실패 사유 확인
8. UI 개선
   - 상태별 컬러/아이콘/애니메이션
   - 다크모드 컬러 대응
9. 내비게이션 안정성
   - 결과 화면에서 Back 시 로딩 화면 재등장 방지

## 화면 구성

- 결제 홈 화면
  - 금액 입력
  - 결제 수단 mock 선택
  - 결제 요청 / 이력 / 로그 이동
- 처리 상태 화면
  - Processing 스피너
  - 뒤로가기 제한 옵션 반영
- 결과 화면
  - 성공/실패/취소/타임아웃 상태 표시
  - 재시도 / 홈 / 로그 버튼
- 이력 화면
  - 최근 결제 목록 (상태/시간/금액)
- 로그 화면
  - 요청/상태 변경 이벤트/상세 사유

## 패키지 구조

```text
app/src/main/java/com/djyoo/payment_flow
├─ presentation
│  ├─ MainActivity
│  ├─ payment (PaymentHomeFragment, PaymentViewModel, UiState/UiEvent)
│  ├─ processing
│  ├─ result
│  ├─ history
│  └─ log
├─ domain
│  └─ usecase
├─ data
│  ├─ repository
│  ├─ remote
│  └─ local
├─ model
└─ di
```

## 실행 방법

### 1) Android Studio에서 실행

1. 프로젝트 열기
2. Gradle Sync
3. `app` 모듈 실행 (`Run 'app'`)

### 2) 터미널 빌드

```bash
./gradlew clean :app:assembleDebug
```

APK 산출물:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 데모 시나리오 추천

1. 금액 입력 후 결제 요청
2. 결과(성공/실패/취소/타임아웃) 확인
3. 실패 시 재시도 버튼 실행
4. 이력 화면에서 저장 내역 확인
5. 로그 화면에서 상태 전이 타임라인 확인
6. 결제 처리 중 앱 종료 후 재실행하여 복원 동작 확인

## 참고 파일

- 설정: `app/build.gradle.kts`
- 매니페스트: `app/src/main/AndroidManifest.xml`
- 네비게이션: `app/src/main/res/navigation/nav_graph.xml`
- 상태/로직 중심:
  - `app/src/main/java/com/djyoo/payment_flow/presentation/payment/PaymentViewModel.kt`
  - `app/src/main/java/com/djyoo/payment_flow/data/repository/PaymentRepositoryImpl.kt`
  - `app/src/main/java/com/djyoo/payment_flow/data/remote/FakePaymentRemoteDataSource.kt`

