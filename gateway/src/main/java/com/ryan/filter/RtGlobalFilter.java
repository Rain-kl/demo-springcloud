package com.ryan.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@Slf4j
public class RtGlobalFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        URI uri = request.getURI();
        long start = System.currentTimeMillis();
        System.out.println("Request URI: " + uri+
                           ", Method: " + request.getMethod() +
                           ", Headers: " + request.getHeaders());
        Mono<Void> filter = chain.filter(exchange).doFinally(
                signalType -> {
                    long cost = System.currentTimeMillis() - start;
                    System.out.println("Response Status: " + response.getStatusCode() +
                                       ", Cost Time: " + cost + "ms" +
                                       ", Request URI: " + uri);
                }
        );
        return filter;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
