package com.example.bank_tcp_exam.simulator.handler;

public interface SimulatorTxHandler {

    // 전문구분 코드
    boolean supports(String txCode);

    // 구현체
    byte[] handle(byte[] rawTelegram, String nodeId);
}