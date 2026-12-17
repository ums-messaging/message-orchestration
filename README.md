# UMS 통합 리소스 모니터링

2026-12-14 KST · Java 17 / Spring Boot 3.5.6 · Windows PowerShell

## 소스와 실행

신규 복제한 origin은 https://github.com/ums-messaging/message-orchestration.git 이다. 원격에 브랜치와 커밋이 없어 승인된 상위 프로젝트의 src, Gradle 정의와 Wrapper를 복제한 main에 통합했다. 최초 커밋 전 상태로 Git에 등록하지 않았다. 기존 복제본은 별도로 유지하며 상위 경로에 전체 TAR 백업 ums-before-integration.tar가 있다. SHA-256은 4656BAEA0809ADA9BB1582A6FE0B1D6997614DDECA523F44ACAAD4F178952441이다.

~~~powershell
Set-Location D:\workspace\ums-team-project\message-orchestration\message-orchestration-integrated
$env:JAVA_HOME='D:\dev\jdk\jdk17'
.\gradlew.bat bootJar test --tests 'com.ums.orchestration.config.monitoring.*'
~~~

업무 실행 시 UMS_DB_URL, UMS_DB_USERNAME, UMS_DB_PASSWORD에 기존 접속값을 보안 설정에서 주입한다. bootstrap.yml, bootstrap-api.yml, bootstrap-scheduler.yml에서 평문 접속 정보를 분리했다. Config Server, Eureka, Kafka, DB, Redis 등 해당 환경의 의존성을 준비한다. 아래 명령은 실제 업무를 실행하므로 검증용으로 사용하지 않는다.

~~~powershell
java -jar build/libs/message-orchestration-0.0.1-SNAPSHOT.jar --spring.profiles.active=local,api
~~~

한 JVM에 한 역할만 선택한다. 별도 콘솔에서 api 대신 upload-consumer, result-consumer, scheduler를 지정한다. 각 콘솔의 Ctrl+C로 종료한다. API의 비웹 강제 설정은 제거했다. Consumer와 Scheduler의 none, Result Listener의 주석은 유지했다. API는 health, prometheus, metrics를 노출하고 응답 시간 히스토그램을 활성화한다. 외부 설정 우선순위에 따라 최종 노출 범위를 확인한다.

## Actuator Bean 이름 충돌 수정 및 전체 컨텍스트 검증

기존 MetricsEndpoint는 Micrometer의 PrometheusMeterRegistry.scrape() 결과를 비웹 프로세스에 HTTP로 전달하는 설정 클래스였다. Spring이 클래스명으로 생성한 기본 Bean 이름 metricsEndpoint가 MetricsEndpointAutoConfiguration의 동명 Bean과 겹쳤다. 이전 조건은 @Bean 메서드에만 적용돼 웹 앱에서도 설정 클래스 자체는 스캔됐다. 기존 ProfileProbe는 일부 자동 구성만 직접 불러와 이 충돌을 놓쳤다.

- 설정 클래스는 NonWebPrometheusConfiguration, 서버 Bean은 nonWebPrometheusServer로 변경했다. @ConditionalOnNotWebApplication과 @Profile을 클래스에 적용했다. Bean 재정의 허용은 사용하지 않는다.
- API는 내장 웹 서버와 Actuator가 /actuator/metrics 및 /actuator/prometheus를 제공한다. 별도 수집 서버를 생성하지 않는다.
- upload-consumer, result-consumer, scheduler는 비웹으로 실행한다. 기존 Prometheus 레지스트리를 공유하며 127.0.0.1에 GET /actuator/prometheus만 제공한다. 기본 포트는 9081, 9082, 9083이다. UMS_MONITORING_PORT는 각 프로세스에 개별 지정한다. 모든 프로세스에 같은 값을 주면 포트가 충돌한다.
- 실제 API 회귀 테스트는 RANDOM_PORT로 전체 컨텍스트를 구성한다. Actuator 타입의 metricsEndpoint가 등록되고 사용자 정의 설정과 서버 Bean은 없음을 확인한다. H2와 격리 설정은 테스트 전용이다.

### 전체 실행 JAR 재검증

아래 명령은 통합본 루트 기준이다. Windows에서 JAVA_HOME을 JDK 17로 지정하고 Prometheus 9091을 준비한다. 8090·9081·9082는 시작 전에 비어 있어야 한다.

~~~powershell
.\gradlew.bat clean build -I monitoring/probe.gradle prepareProfileProbe
powershell.exe -NoProfile -ExecutionPolicy Bypass -File monitoring/check-startup.ps1
~~~

check-startup.ps1은 빌드한 Boot JAR을 PropertiesLauncher로 실행해 실제 MessageOrchestrationApplication의 컴포넌트 스캔, 자동 구성, 프로필 파일을 사용한다. 테스트 클래스 전체를 로드하지 않고 H2 드라이버와 IsolatedStartup만 별도 경로로 추가한다. 테스트용 초기화 코드가 사용자 정의 Kafka 팩토리의 자동 시작을 차단한다. 운영 DB·Config Server·Eureka·Kafka 등을 연결하지 않으며 업무 발송을 호출하지 않는다. 실제 업무 Listener 처리까지 검증한 것은 아니다.

결과는 build/startup-check의 프로필별 log, prom, targets.json 및 지표별 JSON에 저장한다. verification="full-context"로 조회한다. 이 폴더는 다음 clean에서 지워진다. 스크립트는 자신이 실행한 프로세스만 종료하므로 검증 종료 후 활성 업무 앱이 없으면 대상은 DOWN이 된다. 이전 ProfileProbe의 수집 전용 결과와 구분한다.

### 2026-12-14 14:30 KST 검증 결과

Gradle 8.14.3, JDK 17에서 clean build 성공. 기존 5개 테스트가 모두 통과했다. API 컨텍스트 회귀 검증, Actuator 메트릭 타입 확인, S3·실행기·HTTP·JPA 테스트를 포함한다. 기존 JPA 테스트는 비어 있어 실제 DB 동작의 증거로 해석하지 않는다.

| 역할 | PID | 포트 | 컨텍스트 | 비웹 수집 서버 | /actuator/prometheus | /actuator/metrics | Prometheus |
|---|---:|---:|---|---|---|---|---|
| api | 28212 | 8090 | Servlet | 없음 | 200 | 200, 이름 78개 | UP |
| upload-consumer | 22900 | 9081 | 비웹 | 있음 | 200 | 404 | UP |
| result-consumer | 29340 | 9082 | 비웹 | 있음 | 200 | 404 | UP |

세 역할에서 org.springframework.boot.actuate.metrics.MetricsEndpoint가 metricsEndpoint로 등록됐다. Upload 리스너는 등록 1개, 실행 0개였다. Result 리스너는 기존 주석을 유지해 등록되지 않았다. 다른 Bean 및 포트 충돌은 없었다. 검증 종료 후 세 포트가 모두 해제됐다.

~~~promql
count by (process,instance) (jvm_memory_used_bytes{verification="full-context"})
~~~

Prometheus 9091에서 확인한 JVM별 시계열 수는 jvm_memory_used_bytes 8개, executor_active_threads 5개, process_cpu_usage 1개, hikaricp_connections_max 1개다. 최대 연결 설정값은 API 10, Upload 10, Result 5이며 실제 운영 DB에 접속하지 않았다. 아래의 기존 4개 역할 검증은 초기 수집 확인 기록이다. 이번 전체 기동 검증은 Scheduler를 제외한 세 역할이다.

## 초기 수집 전용 검증

~~~powershell
.\gradlew.bat -I monitoring/probe.gradle prepareProfileProbe
powershell.exe -NoProfile -ExecutionPolicy Bypass -File monitoring/run-probe.ps1 -Seconds 240
powershell.exe -NoProfile -ExecutionPolicy Bypass -File monitoring/verify.ps1 -Live
powershell.exe -NoProfile -ExecutionPolicy Bypass -File monitoring/audit-panels.ps1 -OutputFile build/final.json
~~~

테스트 클래스 ProfileProbe는 애플리케이션 전체 스캔 대신 실제 프로필 속성, 실행기 설정, 관측 코드와 웹 자동 구성 일부를 선택한다. 업무 Listener, 스케줄러, DB, AWS 및 이메일 클라이언트는 실행하지 않는다. 8090·9081·9082·9083이 비어 있고 기존 Prometheus가 실행 중일 때 사용한다. 검증용 JVM은 verification=isolated 라벨을 부여하며 지정 시간 뒤 자동 종료한다. 수집 이력에 검증 표본이 남는다. run-probe는 build/probe-targets.json, build/with-probe.json을 생성한다. audit-panels는 전체 변수와 2분 구간으로 즉시 조회하므로 시점에 따라 결과가 다르다.

## 초기 서버 재시작 및 수집 전용 검증 결과

- 2026-12-14 11:54 Prometheus와 Grafana를 기존 경로 및 옵션으로 순차 재시작했다. 직후 PID는 각각 58480, 62380이다. 재시작 전 설정 백업은 prometheus.yml.pre-restart-20261214-115411.bak, conf/umsmon-20261214-115411.bak, DB 백업은 data/grafana.db.pre-ums-20261214-115411.bak이다.
- 기존 Grafana 항목 5개 UID와 버전을 보존했다. UMS Monitoring 폴더와 신규 Dashboard 7개를 실제 DB에서 확인했다. 개요와 SMTP 쿼리를 보정한 JSON 두 개는 conf/ums-backup-20261214-115908/에 이전본을 저장했다. 현재 DB에서 두 UID의 버전 2를 확인했다.
- 기존 3000의 데이터소스 API는 비인증 요청에 401을 반환했다. 임시 검증용 Grafana 13001에서 같은 URL과 UID로 실제 9091을 조회했다. Broker 1대와 화면 렌더링을 확인한 뒤 임시 서버를 종료했다.
- 독립 bootJar, 메인·테스트 컴파일 성공. 오케스트레이션 테스트 3건 통과. 별도 email-message-service는 이전 테스트 2건 통과. 실제 DB·발송·AWS 통합 테스트 및 부하 테스트는 수행하지 않았다.
- 네 프로필 JVM별 메모리 시계열 8개, 테스트 GET 200 두 건, 히스토그램 69개 버킷을 확인했다. 실행 중 7/12 UP, 종료 후 3/12 UP이다. 8000, 8091, 9308은 UP이다. 8190·8290·8191·8291은 연결 거부, 기존 9090은 HTTP 401이다. 기존 대상 주소를 바꾸지 않았다.
- 패널 93개 PromQL 구문과 실제 쿼리 성공. 실행 중 재조회 82개, 종료 후 76개에 유한값이 있었다. 종료 후 개요 7과 연결 1–7은 S3 요청 전, 연결 17과 DB 10은 대여·생성 이벤트 부재, Kafka 10·13은 양의 커밋 속도·처리 표본 부재, API 3·4·6–9는 요청량 또는 버킷 부재가 원인이다. 8091에는 일시적인 수집 공백이 있었고 재조회 시 정상이다.
- 별도 이메일 프로젝트에 계측을 적용했다. monitoring/email-service.patch는 이번 변경 8개 파일만 담으며 재적용하지 않는다. SMTP 생성 수의 실제 Prometheus 이름은 ums_smtp{pool="smtp"}이다.
- 보고서는 D:/workspace/document/ums/UMS_통합_모니터링_구축_보고서.pdf 에 저장한다.

## 설치 경로 및 적용 절차

PowerShell에서 이 README가 있는 복제 폴더를 기준으로 실행한다. 아래는 이미 설치한 구성이다. 실행 중이면 중복 실행하지 않는다.

~~~powershell
Set-Location D:\workspace\ums-team-project\message-orchestration\message-orchestration-integrated
$p = 'D:\dev\prometheus-3.16.0'
$g = 'D:\dev\grafana-enterprise-9.3.6.windows-amd64\grafana-9.3.6'
$env:JAVA_HOME = 'D:\dev\jdk\jdk17'
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\monitoring\verify.ps1 -Live
~~~

- Prometheus 실행 파일은 $p\prometheus.exe, 실제 CWD는 $p, config.file은 prometheus.yml, 실행 인자는 --web.listen-address=:9091 이다. http://localhost:9091/targets 에서 확인한다. HTTP lifecycle은 false이므로 POST reload를 시도하지 않는다.
- 기존 자기 수집 localhost:9090은 DOWN이다. 원본을 보존하기 위해 해당 대상은 유지했다. 기존 gateway-server(8000), message-orchestration(8090,8190,8290), email-message-service(8091,8191,8291)의 1초 주기와 주소를 유지했다. 점검 당시 8000 및 8091만 UP이었다. 기존 세 작업에 environment=local, application=작업명, process=gateway/api/email-service 라벨을 부여했다. 꺼진 포트의 역할은 기존 작업명을 바탕으로 가정했다. 다른 역할로 재사용하면 타깃별 라벨을 조정한다.
- 신규 ums-workers 작업은 15초마다 /actuator/prometheus를 조회한다. ums-kafka-exporter는 30초, timeout 15초, 127.0.0.1:9308/metrics다. instance 라벨로 JVM을 구분한다. 공통 라벨은 Prometheus 수집 시 적용한다.
- 원본 백업은 D:\dev\prometheus-3.16.0\prometheus.yml.ums-20261214-113226.bak 이다. 최초 설치 시 monitoring/install-prometheus.ps1은 원본 해시 확인, 백업, 임시본 promtool 검사, 원자적 교체 순서로 실행된다. 중복 실행을 거부한다. monitoring/targets.yml은 신규 작업 목록이다. 다른 버전의 설정에는 수동 병합이 필요하다.
- Grafana Enterprise 9.3.6은 http://localhost:3000 에서 실행 중이다. 실행 인자와 로그, 읽기 전용 SQLite 조회로 경로와 데이터소스를 확인했다. 기존 조직 1의 Prometheus UID는 N4-_jZVIz이고 URL은 http://localhost:9091 이다. 새 데이터소스를 만들지 않았다.
- 기존 conf/provisioning에는 샘플만 확인됐다. monitoring/install-grafana.ps1은 conf/provisioning/dashboards/umsmon.yml과 conf/umsmon-dashboards 아래 JSON 7개를 새로 설치한다. 같은 경로가 있으면 중단한다. 기존 설정은 덮어쓰지 않았다. 최초 기동 후 UMS Monitoring 폴더에서 조회한다. 이후 파일 확인 주기는 30초다. disableDeletion=true, allowUiUpdates=false이다.

### 시작 및 종료

기존 kafka:9092 터널이 연결된 상태에서 진행한다. 새 터널을 생성하거나 Broker를 시작하지 않는다. 설치 스크립트는 공식 danielqsj/kafka_exporter v1.12.0 Windows amd64 ZIP을 내려받고 GitHub 릴리스 SHA-256과 대조한다.

~~~powershell
# 최초 설치 시에만 사용
# powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\monitoring\exporter.ps1 Install
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\monitoring\exporter.ps1 Start
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\monitoring\exporter.ps1 Status
# 종료할 때만 실행
# powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\monitoring\exporter.ps1 Stop
~~~

설치 경로는 D:\dev\ums-kafka-exporter 이다. 루프백에만 바인딩하고 topic.workers=2를 적용한다. stderr는 해당 폴더의 exporter.err.log에서 확인한다. Stop은 해당 경로의 실행 파일만 대상으로 한다.

Prometheus와 Grafana는 기존 콘솔의 Ctrl+C로 해당 프로세스만 정상 종료한 뒤, 각각 별도 콘솔에서 아래 명령을 실행한다. 재시작 동안 일시적으로 수집과 화면 조회가 중단된다. 기존 콘솔을 관리하는 실행 도구가 있으면 동일 도구에서 재시작한다. 기존 데이터 경로를 유지하기 위해 작업 디렉터리를 변경하지 않는다.

~~~powershell
# 콘솔 1
Set-Location D:\dev\prometheus-3.16.0
.\promtool.exe check config .\prometheus.yml
if ($LASTEXITCODE -eq 0) { .\prometheus.exe --web.listen-address=:9091 }
~~~

~~~powershell
# 콘솔 2
Set-Location D:\dev\grafana-enterprise-9.3.6.windows-amd64\grafana-9.3.6
.\bin\grafana-server.exe
~~~

원복 시 현재 설정을 우선 별도로 백업한다. 설치 후 타인이 수정한 설정이 있는지 비교하고 Prometheus의 위 백업을 복원하거나 이번 추가 부분만 제거한다. Grafana의 새 provider 파일만 provisioning 밖으로 옮기고 서버를 정상 재시작한다. disableDeletion 때문에 등록된 대시보드가 남을 수 있다. 기존 DB나 데이터 폴더를 삭제하지 않는다.

## 애플리케이션 계측

| 역할 | 대상 포트 | Hikari 최대 / 최소 유휴 | 비고 |
|---|---:|---|---|
| api | 8090 | 10 / 5 | 웹 기본 모드 |
| upload-consumer | 9081 | 10 / 2 | send-request-upload |
| result-consumer | 9082 | 5 / 2 | Listener 어노테이션 주석 유지 |
| scheduler | 9083 | 10 / 2 | 신규 메트릭 전용 포트 |
| email-service | 8091 | 기존 설정 | 별도 프로젝트 |

위 네 프로필의 기존 Hikari 획득 제한은 3000ms다. JDBC 설정, 트랜잭션, Kafka poll/ack, 기존 Executor 크기와 거부 정책은 유지한다. 별도 JVM을 기존 배포 방식으로 실행하고 프로필별 외부 설정을 유지한다. 예시는 실행 인자 --spring.profiles.active=local,upload-consumer 또는 local,result-consumer, local,scheduler, local,api 이다. 하나의 JVM에는 하나의 업무 역할만 적용한다. 실제 업무 프로필을 검증 목적으로 기동하지 않는다.

- API 프로필의 bootstrap-api.yml에서 web-application-type: none을 제거했다. 기존 공통 설정은 Actuator 전체 노출을 포함하므로 외부 노출 전 접근 정책을 확인한다. application-api.properties에서 HTTP Histogram만 활성화한다.
- 비웹 Consumer와 Scheduler에서는 JDK HttpServer가 127.0.0.1에 GET /actuator/prometheus만 제공한다. UMS_MONITORING_PORT로 포트 변경 시 targets도 맞춘다. 포트 충돌은 기동 전에 확인한다. 웹 프로세스에서는 기존 Actuator가 사용된다.
- JVM, GC, CPU, HikariCP, Spring Executor는 기본 바인더를 사용한다. 현재 명시적 풀은 sendRequestExecutor, targetGroupUploadExecutor, targetUploadReadExecutor, targetUploadRequestExecutor와 이메일 도메인별 풀이다. scheduler는 자동 계측된다. 별도 수동 ExecutorService 생성은 두 핵심 서비스에서 발견되지 않았다. 라이브러리가 공개하지 않는 내부 풀은 개별 계측하지 않았다.
- PoolMonitoring은 Kafka ConsumerFactory에 MicrometerConsumerListener가 없는 경우만 등록한다. Executor 거부 시 원래 handler로 위임한다. CallerRuns는 shutdown 이전에만 집계한다. 모든 작업을 래핑하지 않으므로 일반 작업의 큐 체류 시간은 별도로 추정하지 않는다.
- S3MetricPublisher는 기존 동기 S3Client에 연결한다. HttpMetric 하위 컬렉션으로부터 leased, available, max, pending과 획득 시간, CoreMetric으로부터 호출 시간, retry, 실패와 식별 가능한 timeout을 기록한다. 호출 시점 표본이며 최초 요청 전에는 NaN이다. updated_seconds로 경과 시간을 확인한다. timeout은 ERROR_TYPE에 timeout이 표시되는 경우만 센다.
- SMTP는 실제 TCP 연결 대신 자체 세션의 생성, 대여, 반환, 대기, 실패를 관측한다. connect는 현재 모의 sleep이다. gmail.com 5, naver.com 3, daum.net 2, 나머지 각 3개라는 설정을 유지한다. 기타 도메인과 Executor는 other로 집계한다. 세션 take에는 제한 시간이 없으므로 timeout을 새로 도입하지 않는다. 획득 시간은 성공한 대여 기준이다.

## 대시보드와 해석

monitoring/dashboards의 01~07 파일은 리소스 개요, JVM과 CPU, HikariCP, Executor, S3 및 SMTP, Kafka, API 성능 순이다. 각 JSON에 실행할 PromQL 전체가 있다. 기본 시간은 최근 1시간, 갱신 주기는 15초다. environment → application → process → instance를 선택한 뒤 DB pool, Executor name, SMTP domain, URI 또는 Kafka consumergroup/topic/partition을 선택한다. 브로커 지표에는 JVM 라벨이 없으므로 프로세스 필터는 Client와 Listener에만 적용한다.

- Kafka는 kafka:9092가 127.0.0.1:9092로 해석되고 session-manager-plugin이 포워딩한다. Kafka 도구 3.8.1, 관측된 이메일 JVM Kafka Client 3.9.1, Broker ID 1이다. Broker API 협상은 Produce 0~13, Fetch 4~18을 확인했다. 이는 Broker의 정확한 배포 버전을 증명하지 않는다.
- Exporter에서 kafka_consumergroup_lag, kafka_consumergroup_current_offset, kafka_topic_partition_current_offset, kafka_consumergroup_members를 읽는다. 토픽/그룹 합계에는 음수 Lag를 포함하지 않는다. Latest와 Committed는 Gauge라서 deriv로 초당 이동량을 근사한다. offset reset, 트랜잭션 및 압축에 따라 실제 메시지 건수와 다를 수 있다. Lag를 양의 커밋 속도로 나눈 값은 적체 분량이며 개별 이벤트의 지연 시간이 아니다. 처리 속도가 0이면 분량은 표시하지 않는다.
- Client에서는 kafka_consumer_fetch_manager_records_consumed_total과 records_lag를 조회한다. spring_kafka_listener_seconds는 호출 성공·실패 및 평균 처리 시간에 사용한다. Spring Cloud Bus는 업무 Client 경로에서 제외한다. 레코드 fetch, offset commit, 실제 발송 성공은 서로 다른 사건이다.
- API는 actuator 경로를 제외한 http_server_requests_seconds의 count, sum, bucket으로 TPS, 평균, P50/P95/P99, 5xx와 4xx+5xx 비율을 계산한다. 요청이 없거나 버킷이 없는 상황은 오류율 0으로 가정하지 않는다.
- 빈 패널은 우선 Prometheus targets의 UP 상태, 배포 버전, 프로필, 메트릭 경로, 라벨을 확인한다. 새로 수집한 시계열은 rate 계산에 여러 표본이 필요하다. Kafka에는 2분 이상의 계산 구간을 권장한다. API의 웹 모드, S3 호출 여부, SMTP 도메인 생성 여부, Listener 활성 여부도 확인한다.

