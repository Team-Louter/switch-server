package kr.it.louter.domain.auth.service;

public interface OAuthCodeService {

    String issue(Long userId);

    Long consume(String code);
}
