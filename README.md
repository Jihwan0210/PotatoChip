# PotatoChip

> 못난이 농산물을 사고파는 마켓플레이스 플랫폼입니다. (팀 프로젝트)

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?logo=springsecurity&logoColor=white)
![JPA](https://img.shields.io/badge/Spring_Data_JPA-59666C?logo=hibernate&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-003545?logo=mariadb&logoColor=white)

## 소개

`PotatoChip`은 상품성이 떨어진다는 이유로 버려지는 못난이 농산물을 판매자와 구매자가 직접 거래하도록 잇는 마켓플레이스입니다. 대우능력개발원 교육 과정의 **팀 프로젝트**로 개발했습니다.

## 기술 스택

| 구분 | 사용 기술 |
|------|-----------|
| Language | Java 21 |
| Framework | Spring Boot (Web, JPA, AOP, Thymeleaf, WebSocket) |
| 인증 | Spring Security, JWT (jjwt 0.11.5) |
| 데이터 | Spring Data JPA, MariaDB |
| AI | Spring AI (Anthropic Claude) |
| 인프라 | Spring Cloud AWS |
| 배포 | Docker, GitHub Actions, AWS EC2 |
| 모니터링 | Spring Boot Actuator, Micrometer, Prometheus, Grafana Cloud |
| 기타 | ModelMapper, Lombok, springdoc-openapi, Kakao Map API |

## 주요 기능

- **상품** - 상품 CRUD, 판매자 전용 권한 제어, 카테고리 / 키워드 검색
- **장바구니** - 할인 시작·종료가 바로 반영되는 현재가 기준 장바구니, 즉시 구매와 요약 금액 계산
- **판매 랭킹** - 기간별 판매 집계
- **지도** - Kakao Map API로 상품별 픽업 위치 표시
- **관리자** - 회원 및 상품 관리
- **부가** - 게시판, 문의, 알림(WebSocket), AI(Claude) 기능

## 배포와 모니터링

`main`에 푸시하면 GitHub Actions가 테스트를 돌리고, 통과하면 Docker 이미지를 빌드해 EC2에 배포합니다. 새 버전이 응답하지 않으면 직전 이미지로 되돌립니다. ([`scripts/deploy.sh`](scripts/deploy.sh))

운영 지표는 Prometheus가 수집해 Grafana Cloud 대시보드에서 봅니다.

```
앱 (관리 포트 8081, /actuator/prometheus)
  ↑ 15초마다 수집
Prometheus (수집 전용 모드, 같은 Docker 네트워크)
  ↑ remote_write
Grafana Cloud (저장, 대시보드)
```

- 지표는 서비스 포트(8080)와 분리한 관리 포트(8081)로만 내보냅니다. 프록시는 8080만 넘기므로 지표 주소는 외부에 노출되지 않습니다. 이 분리는 [`ActuatorPrometheusTest`](src/test/java/com/example/potatochip/ActuatorPrometheusTest.java)로 검증합니다.
- 서버 메모리가 2GB라 Prometheus는 저장 없이 수집만 하도록 띄우고 메모리 상한을 150MB로 두었습니다.
- 응답 시간은 50ms, 100ms, 200ms, 500ms, 1초, 3초 여섯 구간으로 집계합니다.
- 수집 설정은 [`monitoring/`](monitoring) 폴더에 있습니다. Grafana Cloud 주소와 토큰은 저장소에 넣지 않고 서버에만 둡니다.

## 설계 문서

요구사항 정의서 · 기능 정의서 · WBS · 테이블 명세서 · ERD · 아키텍처 구조표를 Notion에 정리했습니다.

- [PotatoChip 설계 문서](https://www.notion.so/42414da76189815d9517d587da1e46d0)

## 디렉토리 구조

```
src/main/java/com/example/potatochip
├─ auth          # 인증 (JWT 필터, 설정)
├─ admin         # 관리자
├─ cart, cartitem # 장바구니, 장바구니 아이템
├─ board         # 게시판
├─ inquiry       # 문의
├─ notification  # 알림 (WebSocket)
├─ ai/claude     # Spring AI (Anthropic Claude)
└─ ...           # 상품, 주문 등 도메인

monitoring       # Prometheus 수집 설정 (docker compose)
scripts          # EC2 배포 스크립트
```

## 실행 방법

```bash
# 1. 저장소 클론
git clone https://github.com/Jihwan0210/PotatoChip.git

# 2. src/main/resources/application.properties 를 만들고 MariaDB, JWT, AI 키, Kakao Map 키 설정

# 3. 실행
./gradlew bootRun
```

## 담당 (유지환)

**팀장**이자 **상품 도메인 오너**로 프로젝트 전반을 주도했습니다.

- 상품 CRUD와 판매자 전용 권한 제어
- 장바구니·주문 금액을 할인 기간이 반영된 현재가로 계산
- 즉시 구매 흐름과 장바구니 요약 금액 계산
- 기간별 판매 랭킹 집계
- develop / feature 브랜치 전략 수립, PR 기반 코드 리뷰 운영
- GitHub Actions 배포 파이프라인과 실패 시 자동 롤백
- Prometheus와 Grafana Cloud로 운영 지표 수집, 지표 포트 분리
- 일정 조율과 문서 총괄
