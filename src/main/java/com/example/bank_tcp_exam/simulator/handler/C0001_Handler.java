package com.example.bank_tcp_exam.simulator.handler;

import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;
import com.example.bank_tcp_exam.protocol.tx.c0001.C0001_Request;
import com.example.bank_tcp_exam.protocol.tx.c0001.C0002_Response;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class C0001_Handler implements SimulatorTxHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Override
    public boolean supports(String txCode) {
        return "C0001".equals(txCode);
    }

    @Override
    public byte[] handle(byte[] rawTelegram, String nodeId) {
        C0001_Request req = C0001_Request.fromBytes(rawTelegram);
        String traceNo = req.commonHeader().traceNo();
        log.info("[node={}] Recv C0001 traceNo={}", nodeId, traceNo);

        C0002_Response res = buildC0002(req, traceNo, nodeId);
        log.info("[node={}] Built C0002 traceNo={} resCode={}",
                nodeId, traceNo, res.commonHeader().responseCode());
        return res.toBytes();
    }

    private C0002_Response buildC0002(C0001_Request req, String traceNo, String nodeId) {
        String now = LocalDateTime.now().format(TIME_FORMATTER);
        ExtraHeader reqExtra = req.extraHeader();

        return new C0002_Response(
                new CommonHeader("C0002", traceNo, now, "00000"),
                new ExtraHeader(
                        reqExtra.agencyCode(),
                        reqExtra.channelType(),
                        nodeId
                ),
                "S",   // serverStatus (1바이트)
                now,   // serverTime (14바이트 yyyyMMddHHmmss)
                new TelegramTrailer("1", "E9F8A7B6", "@@")
        );
    }
}
