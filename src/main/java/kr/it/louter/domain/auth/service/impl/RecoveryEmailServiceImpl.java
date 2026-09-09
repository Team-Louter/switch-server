package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.dto.request.SendRecoveryEmailVerificationRequest;
import kr.it.louter.domain.auth.dto.request.SetRecoveryEmailPasswordRequest;
import kr.it.louter.domain.auth.dto.request.VerifyRecoveryEmailRequest;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.*;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.auth.service.RecoveryEmailService;
import kr.it.louter.domain.auth.service.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RecoveryEmailServiceImpl implements RecoveryEmailService {
    private static final String SCHOOL_EMAIL_DOMAIN =
            "@dgsw.hs.kr";

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ValidationService validationService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void sendVerificationCode(Long userId, SendRecoveryEmailVerificationRequest request) {
        User user = getUser(userId);
        validateSchoolAccount(user);

        String recoveryEmail =
                normalizeEmail(request.getRecoveryEmail());

        validateRecoveryEmail(recoveryEmail);
        validateEmailAvailable(recoveryEmail);

        emailService.sendRecoveryEmailVerification(
                userId,
                recoveryEmail
        );
    }

    @Override
    @Transactional
    public void verifyAndRegister(Long userId, VerifyRecoveryEmailRequest request) {
        User user = getUser(userId);
        validateSchoolAccount(user);

        String recoveryEmail =
                normalizeEmail(request.getRecoveryEmail());

        validateRecoveryEmail(recoveryEmail);
        validateEmailAvailable(recoveryEmail);

        boolean verified = emailService.verifyRecoveryEmail(userId, recoveryEmail, request.getVerificationCode());

        if (!verified) {
            throw new RecoveryEmailVerificationException("인증번호가 잘못되었거나 만료되었습니다.");
        }

        validateEmailAvailable(recoveryEmail);

        user.setRecoveryEmail(recoveryEmail);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new AlreadyUsingEmailException("이미 사용 중인 복구 이메일입니다.");
        }
    }

    @Override
    @Transactional
    public void setPassword(Long userId, SetRecoveryEmailPasswordRequest request) {
        User user = getUser(userId);

        if (user.getUserProvider() != Provider.GOOGLE) {
            throw new ValidationException("Google 가입 사용자만 이 기능을 사용할 수 있습니다.");
        }

        if (user.getRecoveryEmail() == null) {
            throw new RecoveryEmailVerificationException("복구 이메일 인증이 필요합니다.");
        }

        if (user.getUserPassword() != null) {
            throw new PasswordAlreadyExistsException("이미 비밀번호가 설정되어 있습니다.");
        }

        validationService.checkPassword(request.getNewPassword(), request.getConfirmPassword());
        user.setUserPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("사용자를 찾을 수 없습니다."));
    }

    private void validateSchoolAccount(User user) {
        if (!isSchoolEmail(user.getUserEmail())) {
            throw new ValidationException("학교 이메일 사용자만 복구 이메일을 등록할 수 있습니다.");
        }
    }

    private void validateRecoveryEmail(String recoveryEmail) {
        validationService.checkEmail(recoveryEmail);

        if (isSchoolEmail(recoveryEmail)) {
            throw new SchoolEmailCannotBeRecoveryEmailException("학교 이메일은 복구 이메일로 등록할 수 없습니다.");
        }
    }

    private void validateEmailAvailable(String email) {
        boolean exists = userRepository
                        .existsByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(email, email);

        if (exists) {
            throw new AlreadyUsingEmailException("이미 사용 중인 이메일입니다.");
        }
    }

    private boolean isSchoolEmail(String email) {
        return email != null && email.toLowerCase(Locale.ROOT).endsWith(SCHOOL_EMAIL_DOMAIN);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
