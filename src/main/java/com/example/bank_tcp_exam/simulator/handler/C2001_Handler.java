package com.example.bank_tcp_exam.simulator.handler;

import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;
import com.example.bank_tcp_exam.protocol.tx.c2001.C2001_Request;
import com.example.bank_tcp_exam.protocol.tx.c2001.C2002_Response;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class C2001_Handler implements SimulatorTxHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    // 멀티 파드 환경에서는 Redis / DB 등 공유 저장소로 대체 필요
    private final ConcurrentHashMap<String, Boolean> processedTraceNos = new ConcurrentHashMap<>();
    private final AtomicLong balance = new AtomicLong(1_500_000L);

    @Override
    public boolean supports(String txCode) {
        return "C2001".equals(txCode);
    }

    // C2001 요청, C2002 응답
    // 입금요청에 따른 입금응답
    @Override
    public byte[] handle(byte[] rawTelegram, String nodeId) {
        C2001_Request req = C2001_Request.fromBytes(rawTelegram);
        String traceNo = req.commonHeader().traceNo();
        log.info("[node={}] Recv C2001 traceNo={} acc={} amt={}",
                nodeId, traceNo, req.accountNo(), req.amount());

        C2002_Response res = buildC2002(req, traceNo, nodeId);
        log.info("[node={}] Built C2002 traceNo={} resCode={} bal={}",
                nodeId, traceNo, res.commonHeader().responseCode(), res.balanceAfter());
        return res.toBytes();
    }


    //서비스 처리 로직
    private C2002_Response buildC2002(C2001_Request req, String traceNo, String nodeId) {
        String now = LocalDateTime.now().format(TIME_FORMATTER);

        // 거래번호가 있을경우 중복입급
        if (processedTraceNos.putIfAbsent(traceNo, Boolean.TRUE) != null) {
            return createC2002(req, traceNo, now, nodeId, "E0003", "F", "중복추적", balance.get());
        }

        // 요청금액이 숫자가 아닐경우 오류 응답
        long amount = Long.parseLong(req.amount());
        if (amount <= 0) {
            return createC2002(req, traceNo, now, nodeId, "E0002", "F", "금액오류", balance.get());
        }

        // 정상처리(잔액증가)
        long afterBalance = balance.addAndGet(amount);
        return createC2002(req, traceNo, now, nodeId, "00000", "S", "정상입금", afterBalance);
    }

    // 응답생성
    private C2002_Response createC2002(
            C2001_Request req, String traceNo, String now, String nodeId,
            String resCode, String status, String msg, long bal
    ) {
        return new C2002_Response(
                //헤더부
                new CommonHeader("C2002", traceNo, now, resCode),
                new ExtraHeader(req.extraHeader().agencyCode(), req.extraHeader().channelType(), nodeId),

                //바디부
                req.accountNo(),
                req.amount(),
                String.valueOf(bal),
                status,
                msg,

                //테일러부
                new TelegramTrailer("1", "E9F8A7B6", "@@")
        );
    }
}
