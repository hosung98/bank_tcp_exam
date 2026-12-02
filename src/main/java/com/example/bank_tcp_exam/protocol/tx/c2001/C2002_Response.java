package com.example.bank_tcp_exam.protocol.tx.c0001;

import com.example.bank_tcp_exam.codec.ByteCodec;
import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;

public record C0002_Response (
        //헤더부
        CommonHeader commonHeader,
        //부가헤더부
        ExtraHeader extraHeader,

        //바디부
        String accountNo,
        String amount,
        String balanceAfter,
        String processStatus,
        String processMessage,

        //테일러부
        TelegramTrailer trailer
){
    public static final int BODY_LENGTH = 44;
    public static final int TOTAL_LENGTH = 4 + CommonHeader.LENGTH + ExtraHeader.LENGTH + BODY_LENGTH + TelegramTrailer.LENGTH;

    public byte[] toBytes() {
        byte[] body = ByteCodec.concat(
                ByteCodec.encodeLeftPadSpace(accountNo,20),
                ByteCodec.encodeRightPadZero(amount,10),
                ByteCodec.encodeRightPadZero(balanceAfter,14),
                ByteCodec.encodeLeftPadSpace(processStatus,1),
                ByteCodec.encodeLeftPadSpace(processMessage,11)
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


    public static C0002_Response fromBytes(byte[] telegram) {

        //전체 전문길이 체크
        if (telegram.length != TOTAL_LENGTH) {
            throw new IllegalArgumentException(
                    "Invalid C2001 length: expected=" + TOTAL_LENGTH + ", actual=" + telegram.length
            );
        }

        //길이부 = (전체전문길이-길이부)
        int payloadLength = Integer.parseInt(ByteCodec.decodeNumericTrimmed(telegram, 0, 4));
        if (payloadLength != telegram.length - 4) {
            throw new IllegalArgumentException(
                    "Mismatch telegramLength header=" + payloadLength + ", actualPayload=" + (telegram.length - 4)
            );
        }

        // 헤더부
        CommonHeader common = CommonHeader.fromBytes(telegram, 4);
        ExtraHeader extra   = ExtraHeader.fromBytes(telegram, 38);

        // 바디부(전문, 시작위치, 길이)
        int bodyOffset = 54;
        String accountNo      = ByteCodec.decodeRightTrimmed(telegram   , bodyOffset, 20);
        String amount         = ByteCodec.decodeNumericTrimmed(telegram , bodyOffset + 20, 10);
        String balanceAfter   = ByteCodec.decodeNumericTrimmed(telegram , bodyOffset + 30, 14);
        String processStatus  = ByteCodec.decodeRightTrimmed(telegram   , bodyOffset + 44, 1);
        String processMessage = ByteCodec.decodeRightTrimmed(telegram   , bodyOffset + 45, 11);

        // 테일러부
        TelegramTrailer trailer = TelegramTrailer.fromBytes(telegram, bodyOffset + BODY_LENGTH);

        return new C0002_Response(
                common, extra, accountNo, amount, balanceAfter, processStatus, processMessage, trailer
        );    }
}
