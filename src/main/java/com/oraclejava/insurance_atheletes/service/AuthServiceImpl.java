package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.SessionUser;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.exception.LoginFailedException;
import com.oraclejava.insurance_atheletes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    /** 계정 존재 여부를 노출하지 않도록 이메일/비밀번호 오류는 같은 문구를 쓴다. */
    private static final String BAD_CREDENTIALS = "이메일 또는 비밀번호가 올바르지 않습니다.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public SessionUser login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new LoginFailedException(BAD_CREDENTIALS));

        if (user.getPassword() == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new LoginFailedException(BAD_CREDENTIALS);
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new LoginFailedException("로그인할 수 없는 계정입니다. 관리자에게 문의해 주세요.");
        }

        user.recordLogin();
        return SessionUser.from(user);
    }
}
