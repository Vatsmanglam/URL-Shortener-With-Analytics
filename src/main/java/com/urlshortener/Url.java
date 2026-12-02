package com.urlshortener;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="urls")
public class Url {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(name="original_url",nullable=false,columnDefinition="text") String originalUrl;
 @Column(name="short_code",nullable=false,unique=true,length=16) String shortCode;
 @Column(name="created_at",nullable=false) Instant createdAt;
 protected Url(){}
 Url(String originalUrl,String shortCode){this.originalUrl=originalUrl;this.shortCode=shortCode;this.createdAt=Instant.now();}
}