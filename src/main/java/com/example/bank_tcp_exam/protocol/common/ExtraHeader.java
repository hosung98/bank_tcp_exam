package com.example.bank_tcp_exam.protocol.common;

import com.example.bank_tcp_exam.codec.ByteCodec;

public record ExtraHeader(
        String agencyCode,
        String channelType,
        String nodeId
) {
    public static final int LENGTH = 16;

    public byte[] toBytes() {
        return ByteCodec.concat(
                ByteCodec.encodeLeftPadSpace(agencyCode, 6),
                ByteCodec.encodeLeftPadSpace(channelType, 4),
                ByteCodec.encodeLeftPadSpace(nodeId, 6)
        );
    }

    public static ExtraHeader fromBytes(byte[] telegram, int offset) {
        return new ExtraHeader(
                ByteCodec.decodeRightTrimmed(telegram, offset, 6),
                ByteCodec.decodeRightTrimmed(telegram, offset + 6, 4),
                ByteCodec.decodeRightTrimmed(telegram, offset + 10, 6)
        );
    }
}