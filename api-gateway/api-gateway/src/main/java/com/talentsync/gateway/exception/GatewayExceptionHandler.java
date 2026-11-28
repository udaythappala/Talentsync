package com.talentsync.gateway.exception;
import java.time.Instant;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
public final class GatewayExceptionHandler {
 private GatewayExceptionHandler(){}
 public static Mono<Void> write(ServerWebExchange e,HttpStatus status,String message){
  e.getResponse().setStatusCode(status); e.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
  try {byte[] body=new ObjectMapper().writeValueAsBytes(Map.of("timestamp",Instant.now().toString(),"status",status.value(),"error",status.getReasonPhrase(),"message",message,"path",e.getRequest().getPath().value(),"correlationId",e.getAttributeOrDefault("correlationId",e.getRequest().getId())));return e.getResponse().writeWith(Mono.just(e.getResponse().bufferFactory().wrap(body)));}catch(Exception ex){return e.getResponse().setComplete();}
 }
}
