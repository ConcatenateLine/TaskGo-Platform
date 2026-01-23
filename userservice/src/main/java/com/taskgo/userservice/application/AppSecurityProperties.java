package com.taskgo.userservice.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.security")
public class AppSecurityProperties {
    
    private Jwt jwt = new Jwt();
    
    public static class Jwt {
        private String secret;
        private long expiration = 3600000; // 1 hour default
        private long refreshExpiration = 604800000; // 7 days default
        
        public String getSecret() {
            return secret;
        }
        
        public void setSecret(String secret) {
            this.secret = secret;
        }
        
        public long getExpiration() {
            return expiration;
        }
        
        public void setExpiration(long expiration) {
            this.expiration = expiration;
        }
        
        public long getRefreshExpiration() {
            return refreshExpiration;
        }
        
        public void setRefreshExpiration(long refreshExpiration) {
            this.refreshExpiration = refreshExpiration;
        }
    }
    
    public Jwt getJwt() {
        return jwt;
    }
    
    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }
}
