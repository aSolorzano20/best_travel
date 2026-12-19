package com.asa.best_travel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value(value = "${api.base.url}")
    private String baseUrl;

    @Value(value="${api.key}")
    private String apiKey;

    @Value(value="${api.header}")
    private String header;

    @Bean(name="currency")
    public WebClient currencyWebClient() {

        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(header, apiKey)
                .build();
    }
/*
    @Bean(name="base")
    public WebClient baseWebClient() {

        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(header, apiKey)
                .build();
    }*/
}
