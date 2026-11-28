package com.talentsync.gateway.filter;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.*;
import org.slf4j.*;
import reactor.core.publisher.Mono;
import java.util.UUID;
@Component @Order(-300)
public class RequestLoggingFilter implements WebFilter {
 private static final Logger log=LoggerFactory.getLogger(RequestLoggingFilter.class);
 public Mono<Void> filter(ServerWebExchange e,WebFilterChain chain){String id=UUID.randomUUID().toString();e.getAttributes().put("correlationId",id);e.getResponse().getHeaders().set("X-Correlation-Id",id);var next=e.mutate().request(e.getRequest().mutate().headers(h->h.set("X-Correlation-Id",id)).build()).build();return chain.filter(next).doFinally(s->log.info("{} {} {} {}",id,e.getRequest().getMethod(),e.getRequest().getPath().value(),e.getResponse().getStatusCode()));}
}
