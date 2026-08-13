# 동시성 제어 기반 이커머스 주문 서버

동시 주문 상황에서 재고 정합성을 보장하고, 반복 조회 트래픽에 대한 응답 속도를 개선한 개인 프로젝트입니다.

## 기술 스택

- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data JPA
- **Database**: MySQL 8.x, Redis
- **Concurrency**: Redisson (Distributed Lock)
- **Schema Management**: Flyway
- **Infra**: Docker, Docker Compose
- **CI/CD**: GitHub Actions
- **Test**: JUnit 5, AssertJ

## 문제 정의

한정 수량 상품에 여러 사용자가 동시에 주문을 시도하면, 단순 CRUD 구조에서는 재고 수량이 마이너스로 내려가는 **오버셀링(overselling)** 문제가 발생할 수 있습니다. 또한 동일 조건의 상품 조회가 반복되는 트래픽 패턴에서는 매번 DB를 조회하는 것이 비효율적입니다.

이 프로젝트는 위 두 문제를 각각 **분산 락 기반 동시성 제어**와 **캐싱**으로 해결한 사례입니다.

## 아키텍처

```
Client
  │
  ▼
OrderController
  │
  ▼
OrderService  ─────────► Redis (분산 락 획득/해제)
  │  (상품별 락: lock:product:{id})
  ▼
OrderProcessService  ───► @Transactional
  │
  ▼
StockService ─► Stock (재고 차감 + 검증)
```

### 왜 락(OrderService)과 트랜잭션(OrderProcessService)을 분리했는가

`@Transactional`이 걸린 메서드 내부에서 락을 걸고 풀면, DB 커밋이 완료되기 전에 락이 먼저 풀리는 타이밍 문제가 발생할 수 있습니다. 이를 방지하기 위해 락은 트랜잭션 **바깥**(`OrderService`)에서 걸고, 실제 DB 작업은 트랜잭션 **안**(`OrderProcessService`)에서 수행하도록 계층을 분리했습니다. 트랜잭션이 완전히 종료된 이후에 락이 해제되도록 보장하기 위한 설계입니다.

### 캐싱 구조

상품 검색(`카테고리 + 상태` 조합)을 Redis에 캐싱합니다 (`idx_product_category_status` 복합 인덱스와 함께 적용). 상품 상태가 변경되면(`@CacheEvict`) 캐시를 무효화하여 정합성을 유지합니다.

## API

| Method | Endpoint | 설명 |
|---|---|---|
| POST | `/api/orders` | 주문 생성 (분산 락 기반 동시성 제어) |
| GET | `/api/products` | 상품 검색 (카테고리+상태, 캐시 적용) |
| POST | `/api/admin/products` | 상품+초기 재고 등록 |

## 검증 결과

### 1. 동시성 테스트 — 분산 락을 통한 오버셀링 방지

재고 10개인 상품에 100명이 동시에 1개씩 주문을 시도하는 시나리오로 검증했습니다.

| 항목 | 결과 |
|---|---|
| 동시 요청 수 | 100 |
| 초기 재고 | 10 |
| 성공 | 10 |
| 실패 (재고 부족) | 90 |
| 최종 재고 | 0 |

재고 수량만큼만 정확히 성공 처리되었고, 재고가 음수로 내려가는 오버셀링은 발생하지 않았습니다. (테스트 코드: `OrderConcurrencyTest`)

### 2. 캐시 성능 측정

동일 조건(카테고리+상태)으로 5,000건 규모 데이터를 20회 반복 조회하여 측정했습니다. (JVM/커넥션 풀 워밍업 구간인 초반 5회는 측정에서 제외)

| 항목 | 평균 응답시간 |
|---|---|
| 캐시 미적용 (매번 DB 조회) | 약 31 ms |
| 캐시 적용 (캐시 히트) | 약 21 ms |

캐싱 적용 후 약 **1.5배**의 응답 속도 개선을 확인했습니다. (테스트 코드: `CachePerformanceTest`)

## 인프라 / CI

- `docker-compose up -d` 한 번으로 앱, MySQL, Redis 전체 스택이 기동됩니다.
- 스키마는 Flyway 마이그레이션(`V1__init.sql`)으로 관리하며, 애플리케이션은 `ddl-auto: validate`로 엔티티-스키마 일치 여부만 검증합니다.
- GitHub Actions로 push마다 빌드+테스트가 자동 실행되며, 테스트 실행 시 MySQL/Redis를 서비스 컨테이너로 함께 띄워 실제 DB 연결까지 검증합니다.

## 알려진 제한 사항

- 관리자 API(`/api/admin/products`)에 별도 인증/인가가 아직 적용되어 있지 않습니다. 실제 운영 환경에서는 Spring Security 기반 권한 검증이 필요합니다.
- CI 파이프라인의 배포(deploy) 단계는 EC2 환경 설정이 아직 완료되지 않아 별도로 실행하지 않았습니다.

## 실행 방법

```bash
docker-compose up -d
```

또는 테스트만 실행하려면:

```bash
docker-compose up -d mysql redis
./gradlew test --tests "*OrderConcurrencyTest*"
./gradlew test --tests "*CachePerformanceTest*"
```