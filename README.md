# XSD Util (백엔드)

Spring Boot 4.2 · Java 21 · JPA · H2(파일 DB). 인증 없음(사내망 전용).

## 실행

```bash
./gradlew bootRun          # http://localhost:38080
./gradlew test             # API 테스트 (연습 과제 제외)
./gradlew practiceTest     # 연습 과제 테스트만
```

- 데이터는 `./data/xsd-util.mv.db` 에 저장됩니다 (`.gitignore` 처리됨).
- H2 콘솔: http://localhost:38080/h2-console (JDBC URL `jdbc:h2:file:./data/xsd-util;AUTO_SERVER=TRUE`, 사용자 `sa`, 비밀번호 없음)
- 프론트(`xsd_util_front`)는 `npm run dev` 시 `/api` 요청을 38080 으로 프록시합니다.

## API

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/documents` | 문서 목록 (최근 수정 순) |
| POST | `/api/documents` | 문서 생성 (버전 1 생성) |
| GET | `/api/documents/{id}` | 문서 조회 |
| PUT | `/api/documents/{id}` | 문서 수정. 받은 `lockVersion` 을 그대로 보내야 하며, 다르면 409. 내용이 바뀐 경우에만 새 버전 |
| DELETE | `/api/documents/{id}` | 문서와 모든 버전 삭제 |
| GET | `/api/documents/{id}/versions` | 버전 목록 |
| GET | `/api/documents/{id}/versions/{no}` | 버전 스냅샷 |
| GET | `/api/documents/{id}/diff?from=&to=` | 두 버전 비교 → **연습 과제 2** |
| POST | `/api/import/xsd` | XSD 텍스트(text/plain) → 편집기 트리 → **연습 과제 1** |
| POST | `/api/import/xsd/file` | XSD 파일 업로드(multipart, 파트명 `file`, 최대 5MB). BOM·XML 선언 encoding(예: EUC-KR) 반영 후 같은 변환기 사용 |
| GET·POST | `/api/snippets` | 스니펫 목록·생성 |
| GET·PUT·DELETE | `/api/snippets/{id}` | 스니펫 조회·수정·삭제 |
| GET·POST | `/api/attr-presets` | JDBC 속성 프리셋 목록·생성 (첫 기동 시 기본 3개 등록) |
| PUT·DELETE | `/api/attr-presets/{id}` | 프리셋 수정·삭제 |

오류는 `ProblemDetail`(RFC 9457) 형식입니다. 연습 과제가 구현되기 전에는 해당 API 가 **501** 을 돌려줍니다.

## 연습 과제

| 과제 | 구현할 클래스 | 규칙(주석) | 테스트 |
|---|---|---|---|
| 1. XSD 가져오기 | `xsd/importer/DomXsdImporter` | `XsdImporter` | `XsdImporterSpecTest` (8개) |
| 2. 버전 비교 | `xsd/diff/IdTreeDiffer` | `TreeDiffer` | `TreeDifferSpecTest` (12개) |

- 테스트는 `@Tag("practice")` 로 묶여 있어 `./gradlew test` 에서는 빠지고 `./gradlew practiceTest` 로만 돕니다.
- 테스트 픽스처: `src/test/resources/xsd/` (우리 도구가 만든 XSD, DT 전용, ESR 스타일 named type 참조)
- 구현이 끝나면 프론트의 "XSD 가져오기"와 "버전 비교" 버튼이 바로 동작합니다.

## 구조

```
model/        FieldNode, FieldAttr, DocumentContent  (프론트 types.ts 와 같은 모양)
common/       JsonCodec(트리 ↔ JSON 컬럼), 예외, ProblemDetail 핸들러
document/     문서 + 버전 스냅샷 CRUD, 낙관적 락
snippet/      스니펫 CRUD
preset/       JDBC 속성 프리셋 CRUD + 기본값 등록
xsd/importer  [과제 1] XSD → 트리
xsd/diff      [과제 2] 트리 비교
```
