package com.example.bank_tcp_exam;

import com.example.bank_tcp_exam.codec.ByteCodec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ByteCodecTest {
    @Test
    void encodeAndDecodeC2001BodyFields() {
        byte[] accountNo = ByteCodec.encodeLeftPadSpace("110123456789", 20);
        byte[] amount = ByteCodec.encodeRightPadZero("50000", 10);
        byte[] depositor = ByteCodec.encodeLeftPadSpace("홍길동", 10);

        byte[] body = ByteCodec.concat(accountNo, amount, depositor);

        assertEquals(40, body.length);
        assertEquals("110123456789        ", ByteCodec.decodeSlice(body, 0, 20));
        assertEquals("110123456789", ByteCodec.decodeRightTrimmed(body, 0, 20));
        assertEquals("50000", ByteCodec.decodeNumericTrimmed(body, 20, 10));
        assertEquals("홍길동", ByteCodec.decodeRightTrimmed(body, 30, 10));
    }

    @Test
    void truncateKoreanWithoutBreakingCharacter() {
        // '가나다라마바'는 EUC-KR 기준 12바이트 -> 10바이트로 맞추면 '가나다라마'(10바이트)가 됨
        byte[] encoded = ByteCodec.encodeLeftPadSpace("가나다라마바", 10);

        assertEquals(10, encoded.length);
        assertArrayEquals("가나다라마".getBytes(ByteCodec.EUC_KR), encoded);
        assertEquals("가나다라마", ByteCodec.decodeRightTrimmed(encoded, 0, 10));
    }

    @Test
    void throwWhenNumericExceedsLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ByteCodec.encodeRightPadZero("123456", 5)
        );
    }
}
