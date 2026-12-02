package com.example.bank_tcp_exam.simulator;

public interface SimulatorTxHandler {

    boolean supports(String txCode);

    byte[] handle(byte[] rawTelegram, String nodeId);
}