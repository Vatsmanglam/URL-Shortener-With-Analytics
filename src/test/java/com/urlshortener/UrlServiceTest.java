package com.urlshortener;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class UrlServiceTest {
 @Test void acceptsHttps(){assertEquals("https://example.com",UrlService.validate("https://example.com"));}
 @Test void rejectsJavascript(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->UrlService.validate("javascript:alert(1)"));}
 @Test void rejectsNull(){assertThrows(org.springframework.web.server.ResponseStatusException.class,()->UrlService.validate(null));}
}