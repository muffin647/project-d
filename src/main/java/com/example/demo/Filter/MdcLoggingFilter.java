package com.example.demo.Filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // 💡 最も低い数値（優先度最高）を設定
public class MdcLoggingFilter implements Filter {

    private static final String TRANSACTION_ID = "txId"; // MDCに格納するキー名

    // 💡 ロガーを追加
    private static final Logger logger = LoggerFactory.getLogger(MdcLoggingFilter.class);
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            // ➡️ 1. リクエスト開始時: MDCに一意なIDを設定
            String transactionId = UUID.randomUUID().toString();
            MDC.put(TRANSACTION_ID, transactionId);

            // 実際のコントローラー処理の実行
            chain.doFilter(request, response);

        } finally {
            // ⬅️ 2. リクエスト終了時: MDCから設定したキーを必ずクリア
            // これを忘れると、スレッドプールされたスレッドでMDCの値が漏洩する可能性があります
            MDC.remove(TRANSACTION_ID);
        }
    }

}
