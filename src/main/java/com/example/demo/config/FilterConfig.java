package com.example.demo.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.Filter.MdcLoggingFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<MdcLoggingFilter> mdcFilterRegistration(MdcLoggingFilter mdcLoggingFilter) {
        FilterRegistrationBean<MdcLoggingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(mdcLoggingFilter);
        registration.addUrlPatterns("/*"); // 💡 全てのURLに適用
        registration.setOrder(1); // 💡 実行順序を最優先にする
        return registration;
    }

    // MdcLoggingFilter自体は@Componentを付けてDIコンテナに登録しておく
}
