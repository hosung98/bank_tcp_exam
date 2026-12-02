package com.example.bank_tcp_exam.protocol.common;

import com.example.bank_tcp_exam.codec.ByteCodec;

public record CommonHeader(
        String txCode,
        String traceNo,
        String sentAt,
        String responseCode
) {
    public static final int LENGTH = 34;

    // 송신 (값 -> 바이트)
    public byte[] toBytes() {
        return ByteCodec.concat(
                ByteCodec.encodeLeftPadSpace(txCode, 5),
                ByteCodec.encodeRightPadZero(traceNo, 10),
                ByteCodec.encodeLeftPadSpace(sentAt, 14),
                ByteCodec.encodeLeftPadSpace(responseCode, 5)
        );
    }

    // 수신 (바이트 -> 객체)
    public static CommonHeader fromBytes(byte[] telegram, int offset) {
        return new CommonHeader(
                ByteCodec.decodeRightTrimmed(telegram, offset, 5),
                ByteCodec.decodeNumericTrimmed(telegram, offset + 5, 10),
                ByteCodec.decodeRightTrimmed(telegram, offset + 15, 14),
                ByteCodec.decodeRightTrimmed(telegram, offset + 29, 5)
        );
    }
}
