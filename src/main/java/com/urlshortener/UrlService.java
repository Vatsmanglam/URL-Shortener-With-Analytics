package com.urlshortener;
import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class UrlService {
 private final UrlRepository urls; private final ClickRepository clicks; private final StringRedisTemplate redis;
 public UrlService(UrlRepository urls,ClickRepository clicks,StringRedisTemplate redis){this.urls=urls;this.clicks=clicks;this.redis=redis;}
 static String validate(String input){
 try {URI u=URI.create(input.trim());if(u.getHost()==null||u.getUserInfo()!=null||!("http".equalsIgnoreCase(u.getScheme())||"https".equalsIgnoreCase(u.getScheme()))||input.length()>4096)throw new IllegalArgumentException();return u.toASCIIString();}
 catch(RuntimeException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide a valid HTTP or HTTPS URL");}}
 public Map<String,Object> shorten(String input){
 String original=validate(input);
 for(int i=0;i<5;i++){String code=UUID.randomUUID().toString().replace("-","").substring(0,12);
 try{Url u=urls.saveAndFlush(new Url(original,code));cache(u);return Map.of("originalUrl",original,"shortCode",code,"createdAt",u.createdAt);}catch(DataIntegrityViolationException e){if(i==4)throw e;}}
 throw new IllegalStateException();}
 private Url find(String code){return urls.findByShortCode(code).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Short URL not found"));}
 private void cache(Url u){try{redis.opsForValue().set("java-shortener:v1:"+u.shortCode,u.id+"|"+u.originalUrl,Duration.ofHours(1));}catch(RuntimeException ignored){}}
 public String redirect(String code,String agent){
 String value=null;try{value=redis.opsForValue().get("java-shortener:v1:"+code);}catch(RuntimeException ignored){}
 Long id;String original;
 if(value!=null){String[] parts=value.split("\\|",2);id=Long.valueOf(parts[0]);original=parts[1];}else{Url u=find(code);id=u.id;original=u.originalUrl;cache(u);}
 String a=agent==null?"":agent.toLowerCase(Locale.ROOT);
 String device=a.isEmpty()?"Unknown":a.contains("ipad")||a.contains("tablet")?"Tablet":a.contains("mobile")||a.contains("android")?"Mobile":"Desktop";
 String browser=a.contains("edg/")?"Edge":a.contains("opr/")?"Opera":a.contains("firefox/")?"Firefox":a.contains("chrome/")?"Chrome":a.contains("safari/")?"Safari":"Unknown";
 clicks.save(new Click(id,device,browser));return original;}
 public Map<String,Object> analytics(String code){Url u=find(code);return Map.of("originalUrl",u.originalUrl,"shortCode",code,"createdAt",u.createdAt,"clicks",clicks.countByUrlId(u.id),"clickHistory",clicks.findTop100ByUrlIdOrderByClickedAtDesc(u.id).stream().map(c->Map.of("clickedAt",c.clickedAt,"device",c.device,"browser",c.browser)).toList());}
}