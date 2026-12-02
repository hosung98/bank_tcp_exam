package com.example.bank_tcp_exam.simulator;

import com.example.bank_tcp_exam.codec.ByteCodec;
import com.example.bank_tcp_exam.framing.LengthPrefixedFramer;
import com.example.bank_tcp_exam.simulator.handler.SimulatorTxHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class BankSimulatorHandler {
    private final String nodeId;
    private final List<SimulatorTxHandler> handlers;

    public BankSimulatorHandler(String nodeId, List<SimulatorTxHandler> handlers) {
        this.nodeId = nodeId;
        this.handlers = List.copyOf(handlers);
    }

    public void handleOnce(InputStream in, OutputStream out) throws IOException {
        byte[] rawTelegram = LengthPrefixedFramer.readTelegram(in);
        String txCode = ByteCodec.decodeRightTrimmed(rawTelegram, 4, 5);

        SimulatorTxHandler handler = handlers.stream()
                .filter(h -> h.supports(txCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported txCode: " + txCode));

        byte[] responseBytes = handler.handle(rawTelegram, nodeId);
        LengthPrefixedFramer.writeTelegram(out, responseBytes);
    }
}
