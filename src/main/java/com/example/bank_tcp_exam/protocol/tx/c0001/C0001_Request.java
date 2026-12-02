package com.example.bank_tcp_exam.protocol.tx.c0001;

import com.example.bank_tcp_exam.protocol.common.CommonHeader;
import com.example.bank_tcp_exam.protocol.common.ExtraHeader;
import com.example.bank_tcp_exam.protocol.common.TelegramTrailer;

public record DepositRequest(
        CommonHeader commonHeader,
        ExtraHeader extraHeader,
        String accountNo,
        String amount,
        String depositor,
        TelegramTrailer trailer
) {

}




