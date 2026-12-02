package com.example.bank_tcp_exam.framing;

import com.example.bank_tcp_exam.codec.ByteCodec;

import java.io.*;

public final class LengthPrefixedFramer {

    public static final int LENGTH_PREFIX_BYTES = 4;

    private LengthPrefixedFramer() {
    }

    // 전문송신
    public static void writeTelegram(OutputStream out, byte[] fullTelegram) throws IOException {
        out.write(fullTelegram);
        out.flush();
    }

    // 전문수신
    public static byte[] readTelegram(InputStream in) throws IOException {
        byte[] lengthBytes = readExact(in, LENGTH_PREFIX_BYTES);
        String lengthStr = ByteCodec.decodeNumericTrimmed(lengthBytes, 0, LENGTH_PREFIX_BYTES);

        int payloadLength;
        try {
            payloadLength = Integer.parseInt(lengthStr);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid length prefix: [" + new String(lengthBytes, ByteCodec.EUC_KR) + "]", e);
        }

        if (payloadLength < 0) {
            throw new IOException("Negative payload length: " + payloadLength);
        }

        byte[] payloadBytes = readExact(in, payloadLength);

        ByteArrayOutputStream full = new ByteArrayOutputStream(LENGTH_PREFIX_BYTES + payloadLength);
        full.write(lengthBytes);
        full.write(payloadBytes);
        return full.toByteArray();
    }


    /**
     * TCP 스트림에서 '정확히 length 바이트'가 모일 때까지 반복해서 읽습니다.
     * 네트워크 패킷이 쪼개져 들어오는 부분 읽기(Partial Read)를 막고,
     * 중간에 연결이 끊기면(-1) EOFException을 발생시킵니다.
     */
    public static byte[] readExact(InputStream in, int length) throws IOException {
        byte[] buffer = new byte[length];
        int totalRead = 0;
        while (totalRead < length) {
            int read = in.read(buffer, totalRead, length - totalRead);
            if (read == -1) {
                throw new EOFException(
                        "Unexpected EOF while reading exact bytes: expected=" + length + ", read=" + totalRead
                );
            }
            totalRead += read;
        }
        return buffer;
    }
}
