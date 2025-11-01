package com.example.demo.aop;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Aspect
@Component
public class ControllerLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(ControllerLoggingAspect.class);

    // 💡 ポイントカットの定義: @RestControllerが付いたクラス内の全メソッドに適用
    // アプリケーションのパッケージ名に合わせて "com.example.demo.." を調整してください
    @Around("within(@org.springframework.web.bind.annotation.RestController *) && execution(* com.example.demo..*.*(..))")
    public Object logControllerAccess(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        String queryParams = "";
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            Map<String, String[]> parameterMap = request.getParameterMap();
            if (!parameterMap.isEmpty()) {
                queryParams = mapToString(parameterMap);
            }
        }

        // --- 処理開始ログ ---
        // MDCが有効であれば、txIdも自動でログに含まれます
        logger.info("START: Controller Method: {} | Args: {} ", methodName, joinPoint.getArgs());
        if (queryParams.length() > 0) {
            logger.info("Query Params : {}", queryParams);
        }

        Object result;
        try {
            // 本来のControllerメソッドを実行
            result = joinPoint.proceed();

        } catch (Throwable t) {
            // --- エラー終了ログ ---
            long duration = System.currentTimeMillis() - startTime;
            logger.error("ERROR: Controller Method: {} finished in {}ms with Exception: {}",
                    methodName, duration, t.getMessage());
            throw t;
        }

        // --- 処理終了ログ ---
        long duration = System.currentTimeMillis() - startTime;
        logger.info("END: Controller Method: {} finished in {}ms. | Return Type: {}",
                methodName, duration, result != null ? result.getClass().getSimpleName() : "void");

        return result;
    }

    // Map<String, String[]> を整形してログに出力するためのヘルパーメソッド
    private String mapToString(Map<String, String[]> map) {
        Map<String, Object> simpleMap = new HashMap<>();
        for (Map.Entry<String, String[]> entry : map.entrySet()) {
            // パラメータが単一の値であればその値、複数あれば配列として格納
            if (entry.getValue().length == 1) {
                simpleMap.put(entry.getKey(), entry.getValue()[0]);
            } else {
                simpleMap.put(entry.getKey(), Arrays.toString(entry.getValue()));
            }
        }
        return simpleMap.toString();
    }
}
