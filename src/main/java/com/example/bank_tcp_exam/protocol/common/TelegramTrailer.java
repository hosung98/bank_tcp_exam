package com.example.bank_tcp_exam.protocol.common;

import com.example.bank_tcp_exam.codec.ByteCodec;

public record TelegramTrailer(
        String recordCount,
        String checksumHash,
        String endMarker
) {
    public static final int LENGTH = 14;

    public byte[] toBytes() {
        return ByteCodec.concat(
                ByteCodec.encodeRightPadZero(recordCount, 4),
                ByteCodec.encodeLeftPadSpace(checksumHash, 8),
                ByteCodec.encodeLeftPadSpace(endMarker, 2)
        );
    }

    public static TelegramTrailer fromBytes(byte[] telegram, int offset) {
        return new TelegramTrailer(
                ByteCodec.decodeNumericTrimmed(telegram, offset, 4),
                ByteCodec.decodeRightTrimmed(telegram, offset + 4, 8),
                ByteCodec.decodeRightTrimmed(telegram, offset + 12, 2)
        );
    }
}