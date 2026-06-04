package com.library.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.common.result.R;
import com.library.common.result.ResultCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerResponse;

import javax.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import java.util.HashSet;
import java.util.Set;

/**
 * 网关限流规则 —— 基于路由 ID 设置 QPS 阈值。
 * 自定义被限流后返回统一 JSON（429）。
 */
@Configuration
public class GatewayRuleConfig {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @PostConstruct
    public void init() {
        initGatewayRules();
        initBlockHandler();
    }

    private void initGatewayRules() {
        Set<GatewayFlowRule> rules = new HashSet<>();
        rules.add(new GatewayFlowRule("book-service").setCount(10).setIntervalSec(1));
        rules.add(new GatewayFlowRule("borrow-service").setCount(5).setIntervalSec(1));
        rules.add(new GatewayFlowRule("user-service").setCount(10).setIntervalSec(1));
        rules.add(new GatewayFlowRule("file-service").setCount(5).setIntervalSec(1));
        GatewayRuleManager.loadRules(rules);
    }

    private void initBlockHandler() {
        BlockRequestHandler handler = (exchange, t) -> {
            R<Void> body = R.fail(ResultCode.FLOW_LIMITED);
            return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(toJson(body));
        };
        GatewayCallbackManager.setBlockHandler(handler);
    }

    private String toJson(Object o) {
        try { return MAPPER.writeValueAsString(o); }
        catch (Exception e) { return "{\"code\":429,\"message\":\"限流\"}"; }
    }
}
