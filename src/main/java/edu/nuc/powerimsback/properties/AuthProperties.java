package edu.nuc.powerimsback.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "power-ims.auth")
public class AuthProperties {

    private long refreshTokenTimeoutSeconds = 604800;
    private String refreshTokenPrefix = "power:auth:refresh:";

    public long getRefreshTokenTimeoutSeconds() {
        return refreshTokenTimeoutSeconds;
    }

    public void setRefreshTokenTimeoutSeconds(long refreshTokenTimeoutSeconds) {
        this.refreshTokenTimeoutSeconds = refreshTokenTimeoutSeconds;
    }

    public String getRefreshTokenPrefix() {
        return refreshTokenPrefix;
    }

    public void setRefreshTokenPrefix(String refreshTokenPrefix) {
        this.refreshTokenPrefix = refreshTokenPrefix;
    }
}
