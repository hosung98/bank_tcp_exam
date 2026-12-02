# BankLink TCP Socket Simulator & Client

은행 ↔ 기관 고정길이 TCP/IP 소켓 전문 연동 규격(v3.0) 기반의 전문 코덱, 프레이머, 기관 측 클라이언트 및 은행 시뮬레이터 서버 학습 프로젝트입니다.

## 1. 전문 통신 규약 요약 (v3.0)

* **전송 / 인코딩:** TCP/IP 고정길이 소켓, 문자셋 `EUC-KR` (한글 2B / 영문·숫자·공백 1B)
* **5단 구조:** `길이부(4B)` + `공통헤더(34B)` + `부가헤더(16B)` + `개별바디` + `테일부(14B)`
* **길이부 계산:** 길이부(4B) 자기 자신을 제외한 후속 전체 바이트 수 (`0` 좌측패딩 4자리)
* **정렬/패딩:** 숫자(`N`) 우측정렬·좌측 `'0'` 패딩 / 문자(`A/N`, `K`) 좌측정렬·우측 `' '` 패딩
* **타임아웃 & 운영 정책:**
    * Connect Timeout `2,000ms` / Read Timeout `5,000ms`
    * 폴링(`C0001`): 30~60초 주기, 연속 3회 무응답 시 재접속 / `serverStatus` `'D'` 또는 Read Timeout 시 신규 업무전문 송신 중단 후 폴링 감시
    * 망취소(`C2003`): `C2001` Read Timeout 시 미확정 거래 무효화 (`traceNo` + `accountNo` + `amount` 3중 대조)
    * 입금통지(`N1001` → `N1002`): 은행 선발신 Push 수신 시 `N1002`(ACK) 회신

### 전문별 바이트 레이아웃

| 전문구분 | 전문명 | 방향 | 길이부 | 공통헤더 | 부가헤더 | 개별바디 | 테일부 | 길이부값(본문+테일) | 총 전송바이트 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `C0001` | 폴링요청 | 기관 → 은행 | 4 | 34 | 16 | 0 | 14 | `0064` (64B) | 68B |
| `C0002` | 폴링응답 | 은행 → 기관 | 4 | 34 | 16 | 15 | 14 | `0079` (79B) | 83B |
| `C2001` | 입금요청 | 기관 → 은행 | 4 | 34 | 16 | 40 | 14 | `0104` (104B) | 108B |
| `C2002` | 입금응답 | 은행 → 기관 | 4 | 34 | 16 | 56 | 14 | `0120` (120B) | 124B |
| `C2003` | 입금취소요청(망취소) | 기관 → 은행 | 4 | 34 | 16 | 40 | 14 | `0104` (104B) | 108B |
| `C2004` | 입금취소응답 | 은행 → 기관 | 4 | 34 | 16 | 22 | 14 | `0086` (86B) | 90B |
| `N1001` | 입금통지(Push) | 은행 → 기관 | 4 | 34 | 16 | 40 | 14 | `0104` (104B) | 108B |
| `N1002` | 통지응답(ACK) | 기관 → 은행 | 4 | 34 | 16 | 11 | 14 | `0075` (75B) | 79B |

### 주요 응답코드

| 응답코드 | 처리상태 | 결과메시지 | 설명 |
| :--- | :---: | :--- | :--- |
| `00000` | `S` | 정상처리 | 정상입금 / 정상취소 / 정상수신 처리 완료 |
| `E0001` | `F` | 계좌없음 | 존재하지 않거나 입금 불가 계좌번호 |
| `E0002` | `F` | 금액오류 | 입금액 0 이하 또는 한도/형식 오류 |
| `E0003` | `F` | 중복추적 | 동일 `traceNo` 중복 요청 감지 |
| `E1001` | `F` | 원거래없음 | 망취소(`C2003`) 대상 원거래 불일치 또는 미처리 |
| `E9999` | `F` | 시스템오류 | 내부 시스템 오류 |

---

## 2. 패키지 구조

```text
src/main/java/com/example/banklink
├── BankLinkApplication.java
├── config
│   └── BankSocketProperties.java
├── codec
│   ├── ByteCodec.java
│   └── ChecksumUtil.java
├── framing
│   └── LengthPrefixedFramer.java
├── protocol
│   ├── common
│   │   ├── CommonHeader.java       # 공통헤더 (34B)
│   │   ├── ExtraHeader.java        # 부가헤더 (16B)
│   │   └── TelegramTrailer.java    # 테일부 (14B)
│   ├── tx
│   │   ├── c0001
│   │   │   ├── C0001_Request.java      # C0001 폴링요청
│   │   │   └── C0002_Response.java     # C0002 폴링응답
│   │   ├── c2001
│   │   │   ├── C2001_Request.java      # C2001 입금요청
│   │   │   └── C2002_Response.java     # C2002 입금응답
│   │   ├── c2003
│   │   │   ├── C2003_Request.java      # C2003 입금취소요청(망취소)
│   │   │   └── C2004_Response.java     # C2004 입금취소응답
│   │   └── n1001
│   │       ├── N1001_Notice.java       # N1001 입금통지(Push)
│   │       └── N1002_Ack.java          # N1002 통지응답(ACK)
│   └── TelegramCodec.java
├── client
│   ├── BankSocketClient.java
│   ├── PollingScheduler.java
│   └── DepositClientService.java
└── simulator
    ├── BankSimulatorServer.java
    ├── BankSimulatorHandler.java
    └── handler
        ├── SimulatorTxHandler.java
        └── C2001_DepositHandler.java

src/test/java/com/example/banklink
├── codec/ByteCodecTest.java
├── framing/LengthPrefixedFramerTest.java
└── protocol/C2001_C2002_CodecTest.java