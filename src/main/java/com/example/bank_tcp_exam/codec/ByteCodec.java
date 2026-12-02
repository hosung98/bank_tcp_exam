package com.example.bank_tcp_exam.codec;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

public class ByteCodec {

    public static final Charset EUC_KR = Charset.forName("EUC_KR");

    private ByteCodec() {}

    /**
     * 좌측 정렬, 우측 공백(' ') 패딩 (A/N, K 타입용).
     * EUC-KR 기준 targetLength 초과 시 한글 글자가 깨지지 않도록 문자 단위로 절단합니다.
     */
    public static byte[] encodeLeftPadSpace(String value, int targetLength) {
        validateTargetLength(targetLength);
        String safe = (value == null) ? "" : value;
        String truncated = truncateToMaxBytes(safe, targetLength);
        byte[] raw = truncated.getBytes(EUC_KR);

        byte[] result = new byte[targetLength];
        Arrays.fill(result, (byte) ' ');
        System.arraycopy(raw, 0, result, 0, Math.min(raw.length, targetLength));
        return result;
    }
    /**
     * 우측 정렬, 좌측 '0' 패딩 (N 타입용).
     * targetLength를 초과하면 상위 자릿수 유실 방지를 위해 예외를 던집니다.
     */
    public static byte[] encodeRightPadZero(String numericValue, int targetLength) {
        validateTargetLength(targetLength);
        String digits = (numericValue == null || numericValue.isBlank()) ? "0" : numericValue.trim();
        byte[] raw = digits.getBytes(EUC_KR);
        if (raw.length > targetLength) {
            throw new IllegalArgumentException(
                    "Numeric value length (" + raw.length + ") exceeds targetLength (" + targetLength + "): " + digits
            );
        }

        byte[] result = new byte[targetLength];
        Arrays.fill(result, (byte) '0');
        System.arraycopy(raw, 0, result, targetLength - raw.length, raw.length);
        return result;
    }

    /**
     * 전문 byte[]에서 [offset, offset + length) 구간을 잘라 EUC-KR 문자열로 반환합니다.
     */
    public static String decodeSlice(byte[] telegram, int offset, int length) {
        validateSlice(telegram, offset, length);
        return new String(telegram, offset, length, EUC_KR);
    }

    /**
     * 우측 패딩 공백(' ')만 제거해 반환합니다.
     */
    public static String decodeRightTrimmed(byte[] telegram, int offset, int length) {
        String raw = decodeSlice(telegram, offset, length);
        int end = raw.length();
        while (end > 0 && raw.charAt(end - 1) == ' ') {
            end--;
        }
        return raw.substring(0, end);
    }

    /**
     * 좌측 '0' 및 양끝 공백을 제거해 반환합니다. 값이 모두 '0'이면 "0"을 반환합니다.
     */
    public static String decodeNumericTrimmed(byte[] telegram, int offset, int length) {
        String raw = decodeSlice(telegram, offset, length).trim();
        if (raw.isEmpty()) {
            return "";
        }
        int idx = 0;
        while (idx < raw.length() - 1 && raw.charAt(idx) == '0') {
            idx++;
        }
        return raw.substring(idx);
    }

    /**
     * 여러 byte[] 조각을 순서대로 합칩니다.
     */
    public static byte[] concat(byte[]... parts) {
        int totalLength = 0;
        for (byte[] part : parts) {
            totalLength += part.length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        for (byte[] part : parts) {
            buffer.put(part);
        }
        return buffer.array();
    }

    private static String truncateToMaxBytes(String text, int maxBytes) {
        if (text.getBytes(EUC_KR).length <= maxBytes) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        int currentBytes = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int charBytes = String.valueOf(ch).getBytes(EUC_KR).length;
            if (currentBytes + charBytes > maxBytes) {
                break;
            }
            sb.append(ch);
            currentBytes += charBytes;
        }
        return sb.toString();
    }

    private static void validateTargetLength(int targetLength) {
        if (targetLength < 0) {
            throw new IllegalArgumentException("targetLength must be >= 0: " + targetLength);
        }
    }

    private static void validateSlice(byte[] telegram, int offset, int length) {
        if (telegram == null) {
            throw new IllegalArgumentException("telegram must not be null");
        }
        if (offset < 0 || length < 0 || offset + length > telegram.length) {
            throw new IndexOutOfBoundsException(
                    "Invalid slice offset=" + offset + ", length=" + length + ", total=" + telegram.length
            );
        }
    }

}
