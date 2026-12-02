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