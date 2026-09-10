package kr.it.louter.domain.auth.service;

public interface RedisService {
    void setRefreshToken(String key, String value, long duration);

    String getRefreshToken(String key);

    String getAndDelete(String key);

    void deleteRefreshToken(String key);

    void addToBlacklist(String token, long expiration);

    boolean isBlacklisted(String token);

    long increment(String key, long duration);
}
