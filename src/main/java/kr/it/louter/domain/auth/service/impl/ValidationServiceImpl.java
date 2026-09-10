package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.exception.AlreadyUsingEmailException;
import kr.it.louter.domain.auth.exception.ValidationException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidationServiceImpl implements ValidationService {
    private final UserRepository userRepository;

    @Override
    public void checkNull(SignupRequest signupRequest) {
        Integer studentId = signupRequest.getStudentId();
        String userName = signupRequest.getUserName();
        String userEmail = signupRequest.getUserEmail();
        String userPassword = signupRequest.getUserPassword();
        String confirmPassword = signupRequest.getConfirmPassword();

        if (studentId == null) {
            throw new ValidationException("학번을 입력해주세요");
        }
        if (userName.isEmpty()){
            throw new ValidationException("닉네임을 입력해주세요");
        }
        if(userPassword.isEmpty()){
            throw new ValidationException("비밀번호를 입력해주세요");
        }
        if(confirmPassword.isEmpty()){
            throw new ValidationException("비밀번호가 일치하지 않습니다");
        }
        if(userEmail.isEmpty()){
            throw new ValidationException("이메일을 입력해주세요");
        }
    }

    @Override
    public void checkNull(LoginRequest loginRequest) {
        String userEmail = loginRequest.getUserEmail();
        String userPassword = loginRequest.getUserPassword();
        if (userEmail.isEmpty()){
            throw new ValidationException("이메일을 입력해주세요");
        } if (userPassword.isEmpty()) {
            throw new ValidationException("비밀번호를 입력해주세요");
        }
    }

    @Override
    public void checkPassword(String password, String confirmPassword) {
        if (password.length() < 8 || password.length() > 20) {
            throw new ValidationException("비밀번호 길이가 잘못되었습니다");
        }
        if (!password.matches("^[A-Za-z0-9@$!%*?&]+$")) {
            throw new ValidationException("비밀번호에 영어, 숫자, 특수문자만 사용해주세요");
        }
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*?&]).+$")) {
            throw new ValidationException("비밀번호에 영어, 숫자, 특수문자를 포함해주세요");
        }
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("비밀번호가 일치하지 않습니다.");
        }
    }

    @Override
    public void checkEmail(String email) {
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ValidationException("잘못된 이메일입니다");
        }
    }

    @Override
    public void checkExistAccount(String userEmail, Provider provider) {
        boolean exists = userRepository
                        .existsByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(userEmail, userEmail);

        if (exists) {
            throw new AlreadyUsingEmailException("중복된 이메일입니다.");
        }
    }
}
