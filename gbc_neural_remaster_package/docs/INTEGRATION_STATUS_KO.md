# GBC Neural Remaster 통합 패키지 안내

## 이 패키지에 포함된 것

1. `.github/workflows/neural-remaster-build.yml`
   - GitHub Actions 수동 실행 및 관련 파일 변경 시 자동 실행
   - 저장소 루트의 Android Gradle 프로젝트를 `assembleDebug`로 빌드
   - APK 및 SHA-256 파일을 Artifact로 업로드
2. `EnhancementMode.java`
   - Original / Pixel-preserving / Illustration AI 모드 구분용 enum
3. `PixelPreservingScaler.java`
   - RGBA 프레임의 정수배 최근접 보간
   - 픽셀 기하를 보존하는 전통적 스케일러이며 AI 모델이 아님
4. `TemporalFrameGate.java`
   - 프레임 간 차이가 큰 장면을 감지하는 보수적 게이트
   - 잔상 방지를 위해 프레임 블렌딩은 수행하지 않음

## 반드시 알아야 할 구현 상태

이 파일들은 앱에 추가할 수 있는 기반 코드입니다. 현재 패키지만 업로드한다고 해서 다음 기능이 완성되는 것은 아닙니다.

- 기존 `Renderer.java`의 실제 프레임 콜백에 위 클래스를 연결하는 작업
- ONNX Runtime 세션 생성 및 실제 일러스트 업스케일 모델 추론
- Qualcomm QNN HTP EP 등록, 장치 탐색 및 CPU fallback 검증
- 움직임 추정 기반 temporal stabilization
- OpenGL ES 텍스처 경로로 기존 Bitmap/Canvas 렌더링 교체
- 실제 GB/GBC ROM별 실행, 오디오, 저장/불러오기 및 성능 검증

특히 PixelPreservingScaler는 AI가 아니라 도트 경계 보존형 기본 확대 처리입니다. 이 구분을 숨기지 않습니다.

## GitHub 웹사이트에서 적용

1. 저장소의 `Add file` → `Upload files`로 압축을 푼 폴더 안의 파일을 업로드합니다.
2. `.github/workflows/neural-remaster-build.yml` 경로가 정확히 유지되도록 업로드합니다.
3. Java 파일은 기존 프로젝트의 `app/src/main/java/com/example/ggboy/ai/` 경로에 추가합니다.
4. `Commit changes`를 누릅니다.
5. `Actions` → `GBC Neural Remaster - Build APK` → `Run workflow` → `main` → `Run workflow`를 실행합니다.
6. 완료된 실행의 `Artifacts`에서 `gbc-neural-remaster-debug`를 다운로드합니다.

## 빌드 전제

- 저장소 루트에 `gradlew`, `settings.gradle` 또는 `settings.gradle.kts`, `app/`이 있어야 합니다.
- 앱의 실제 패키지명이 `com.example.ggboy`가 아니라면 Java 파일의 경로와 package 선언을 실제 패키지에 맞춰야 합니다.
- 기존 workflow를 삭제할 필요는 없습니다. 새 workflow를 별도로 추가해 비교 실행할 수 있습니다.
