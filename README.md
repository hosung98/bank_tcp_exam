src/main/java/com/example/banklink
├── BankLinkApplication.java
│
├── config                      # 설정 프로퍼티 및 소켓/타임아웃 설정
│   └── BankSocketProperties.java
│
├── codec                       # 바이트 패딩·절단·슬라이싱 유틸
│   ├── ByteCodec.java
│   └── ChecksumUtil.java
│
├── framing                     # TCP 스트림 길이 기반 읽기/쓰기(Partial Read 방지)
│   └── LengthPrefixedFramer.java
│
├── protocol                    # 전문 공통부 및 거래별 레이아웃 모델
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
│   └── TelegramCodec.java          # 전문 조립/파싱 또는 디스패처
│
├── client                      # 기관 측 소켓 클라이언트(송신/폴링/망취소/ACK)
│   ├── BankSocketClient.java
│   ├── PollingScheduler.java
│   └── DepositClientService.java
│
└── simulator                   # 학습용 은행 측 소켓 시뮬레이터 서버
    ├── BankSimulatorServer.java
    ├── BankSimulatorHandler.java
    └── handler
        ├── SimulatorTxHandler.java
        └── C2001_DepositHandler.java




src/test/java/com/example/banklink
├── codec/ByteCodecTest.java
├── framing/LengthPrefixedFramerTest.java
└── protocol/C2001_C2002_CodecTest.java