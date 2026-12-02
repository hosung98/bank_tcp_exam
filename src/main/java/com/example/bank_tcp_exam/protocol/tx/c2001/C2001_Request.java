package com.example.bank_tcp_exam.protocol.tx.c2001;

import com.example.bank_tcp_exam.codec.ByteCodec;
import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;

public record C2001_Request(
        //헤더부
        CommonHeader commonHeader,
        ExtraHeader extraHeader,

        //바디부
        String accountNo,
        String amount,
        String depositor,

        //테일러부
        TelegramTrailer trailer
) {
    public static final int BODY_LENGTH = 40;
    public static final int TOTAL_LENGTH = 4 + CommonHeader.LENGTH + ExtraHeader.LENGTH + BODY_LENGTH + TelegramTrailer.LENGTH;

    // 송신(객체 -> 바이트)
    public byte[] toBytes() {
        byte[] body = ByteCodec.concat(
                ByteCodec.encodeLeftPadSpace(accountNo, 20),
                ByteCodec.encodeRightPadZero(amount, 10),
                ByteCodec.encodeLeftPadSpace(depositor, 10)
        );
        byte[] payload = ByteCodec.concat(
                commonHeader.toBytes(),
                extraHeader.toBytes(),
                body,
                trailer.toBytes()
        );
        byte[] lengthPrefix = ByteCodec.encodeRightPadZero(String.valueOf(payload.length), 4);
        return ByteCodec.concat(lengthPrefix, payload);
    }

    // 수신(바이트 -> 객체)
    public static C2001_Request fromBytes(byte[] telegram) {
        if (telegram.length != TOTAL_LENGTH) {
            throw new IllegalArgumentException(
                    "Invalid C2001 length: expected=" + TOTAL_LENGTH + ", actual=" + telegram.length
            );
        }
        int payloadLength = Integer.parseInt(ByteCodec.decodeNumericTrimmed(telegram, 0, 4));
        if (payloadLength != telegram.length - 4) {
            throw new IllegalArgumentException(
                    "Mismatch telegramLength header=" + payloadLength + ", actualPayload=" + (telegram.length - 4)
            );
        }

        CommonHeader common = CommonHeader.fromBytes(telegram, 4);
        ExtraHeader extra = ExtraHeader.fromBytes(telegram, 38);

        int bodyOffset = 54;
        String accountNo = ByteCodec.decodeRightTrimmed(telegram, bodyOffset, 20);
        String amount = ByteCodec.decodeNumericTrimmed(telegram, bodyOffset + 20, 10);
        String depositor = ByteCodec.decodeRightTrimmed(telegram, bodyOffset + 30, 10);
        TelegramTrailer trailer = TelegramTrailer.fromBytes(telegram, bodyOffset + BODY_LENGTH);

        return new C2001_Request(common, extra, accountNo, amount, depositor, trailer);
    }
}


