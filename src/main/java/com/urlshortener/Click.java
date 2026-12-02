package com.urlshortener;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="click_analytics")
public class Click {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(name="url_id",nullable=false) Long urlId;
 @Column(name="clicked_at",nullable=false) Instant clickedAt;
 @Column(nullable=false,length=32) String device;
 @Column(nullable=false,length=32) String browser;
 protected Click(){}
 Click(Long id,String device,String browser){this.urlId=id;this.device=device;this.browser=browser;this.clickedAt=Instant.now();}
}