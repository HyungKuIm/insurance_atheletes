package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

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
}
