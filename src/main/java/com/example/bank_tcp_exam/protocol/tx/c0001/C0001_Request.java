package com.example.bank_tcp_exam.protocol.tx.c0001;

import com.example.bank_tcp_exam.codec.ByteCodec;
import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;

public record C0001_Request(
        //헤더부
        CommonHeader commonHeader,
        ExtraHeader extraHeader,

        //테일러부
        TelegramTrailer trailer
) {
    public static final int BODY_LENGTH  = 0; //바디 길이 없음
    public static final int TOTAL_LENGTH = 4 + CommonHeader.LENGTH + ExtraHeader.LENGTH + BODY_LENGTH + TelegramTrailer.LENGTH;

    //송신(객체 -> 바이트)
    public byte[] toBytes() {
        byte[] payload = ByteCodec.concat(
                commonHeader.toBytes(),
                extraHeader.toBytes(),
                trailer.toBytes()
        );
        byte[] lengthPrefix = ByteCodec.encodeRightPadZero(String.valueOf(payload.length), 4);
        return ByteCodec.concat(lengthPrefix, payload);
    }

    // 수신(바이트 -> 객체)
    public static C0001_Request fromBytes(byte[] telegram) {
        if (telegram.length != TOTAL_LENGTH) {
            throw new IllegalArgumentException(
                    "Invalid C0001 length: expected=" + TOTAL_LENGTH + ", actual=" + telegram.length
            );
        }

        // 헤더부(전문, 시작위치, 길이)
        CommonHeader common = CommonHeader.fromBytes(telegram, 4);

        // 부가헤더부(전문, 시작위치, 길이)
        ExtraHeader extra = ExtraHeader.fromBytes(telegram, 38);

        // 테일러부(전문, 시작위치, 길이)
        TelegramTrailer trailer = TelegramTrailer.fromBytes(telegram, 54+BODY_LENGTH);

        return new C0001_Request(common, extra, trailer);
    }
}


