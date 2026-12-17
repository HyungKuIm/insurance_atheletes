package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.repository.AthleteRepository;
import com.oraclejava.insurance_atheletes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AthleteRepository athleteRepository;

    @Override
    public Page<User> getUserList(int page, String keyword) {
        Pageable pageable = PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "userId"));

        if (!StringUtils.hasText(keyword)) {
            return userRepository.findAll(pageable);
        }
        String kw = keyword.trim();
        return userRepository.findByNameContainingOrEmailContaining(kw, kw, pageable);
    }

    @Override
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "회원을 찾을 수 없습니다. id=" + userId));
    }

    @Override
    public Optional<Athlete> getAthleteByUserId(Long userId) {
        return athleteRepository.findByUserIdWithTeamAndSport(userId);
    }
}
