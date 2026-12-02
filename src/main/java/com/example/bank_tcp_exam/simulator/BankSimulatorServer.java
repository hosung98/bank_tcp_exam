package com.example.bank_tcp_exam.simulator;

import com.example.bank_tcp_exam.simulator.handler.C0001_Handler;
import com.example.bank_tcp_exam.simulator.handler.C2001_Handler;
import com.example.bank_tcp_exam.simulator.handler.SimulatorTxHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class BankSimulatorServer {

    private final int port;
    private final String nodeId;
    private final BankSimulatorHandler simulatorHandler;
    private final ExecutorService sessionPool = Executors.newCachedThreadPool();

    public BankSimulatorServer(int port, String nodeId, BankSimulatorHandler simulatorHandler) {
        this.port = port;
        this.nodeId = nodeId;
        this.simulatorHandler = simulatorHandler;
    }


    // 어플리케이션 시작점
    public static void main(String[] args) throws IOException {

        //포트
        int port = Integer.parseInt(System.getProperty("server.port", "9001"));

        //노드ID
        String nodeId = System.getProperty("node.id", System.getenv().getOrDefault("NODE_ID", "BNK01"));

        // 핸들러 등록
        BankSimulatorHandler handler = new BankSimulatorHandler(
                nodeId,
                List.<SimulatorTxHandler>of(
                        new C2001_Handler(),
                        new C0001_Handler()
                )
        );
        new BankSimulatorServer(port, nodeId, handler).start();
    }

    public void start() throws IOException {
        log.info("===================================================================================");
        log.info("[node={}] BankSimulatorServer listening on port {}", nodeId, port);
        log.info("===================================================================================");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                log.info("[node={}] Client connected from {}", nodeId, socket.getRemoteSocketAddress());
                sessionPool.submit(() -> runSession(socket));
            }
        }
    }

    private void runSession(Socket socket) {
        try (socket;
             var in = socket.getInputStream();
             var out = socket.getOutputStream()) {

            while (true) {
                simulatorHandler.handleOnce(in, out);
            }
        } catch (IOException e) {
            log.info("[node={}] Session closed: {}", nodeId, e.getMessage());
        }
    }
}