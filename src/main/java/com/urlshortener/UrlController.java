package com.urlshortener;
import java.net.URI;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import jakarta.servlet.http.HttpServletRequest;
@RestController
public class UrlController {
 private final UrlService service;private final StringRedisTemplate redis;
 public UrlController(UrlService service,StringRedisTemplate redis){this.service=service;this.redis=redis;}
 public record ShortenRequest(String url){}
 @GetMapping("/") public String home(){return "Backend is running";}
 @PostMapping("/shorten") public ResponseEntity<?> shorten(@RequestBody ShortenRequest body,HttpServletRequest request){
 String key="java-shortener:limit:"+request.getRemoteAddr();
 Long count=redis.execute(new DefaultRedisScript<Long>("local n=redis.call('INCR',KEYS[1]); if n==1 then redis.call('EXPIRE',KEYS[1],900) end; return n",Long.class),java.util.List.of(key));
 if(count!=null&&count>10)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Try again later");
 return ResponseEntity.status(201).body(Map.of("message","Short URL created successfully","data",service.shorten(body.url())));}
 @GetMapping("/{code:[a-f0-9]{12}}") public ResponseEntity<Void> redirect(@PathVariable String code,@RequestHeader(value="User-Agent",required=false) String agent){return ResponseEntity.status(302).location(URI.create(service.redirect(code,agent))).build();}
 @GetMapping("/analytics/{code}") public Map<String,Object> analytics(@PathVariable String code){return Map.of("message","Analytics fetched successfully","data",service.analytics(code));}
}