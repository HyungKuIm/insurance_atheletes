package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.UserUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.entity.Team;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.AthleteRepository;
import com.oraclejava.insurance_atheletes.repository.SportRepository;
import com.oraclejava.insurance_atheletes.repository.TeamRepository;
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

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AthleteRepository athleteRepository;
    private final SportRepository sportRepository;
    private final TeamRepository teamRepository;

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

    @Override
    @Transactional
    public void updateUser(Long userId, UserUpdateForm form) {
        User user = getUser(userId);

        String email = form.getEmail().trim();
        if (userRepository.existsByEmailAndUserIdNot(email, userId)) {
            throw new FieldValidationException("email", "이미 사용 중인 이메일입니다.");
        }
        user.update(form.getName().trim(), email, blankToNull(form.getPhone()),
                form.getRole(), form.getStatus());

        // 선수 여부는 폼 값이 아니라 DB 기준으로 판단
        Optional<Athlete> athleteOpt = athleteRepository.findByUserIdWithTeamAndSport(userId);
        if (athleteOpt.isEmpty()) {
            return;
        }

        if (form.getSportId() == null) {
            throw new FieldValidationException("sportId", "종목을 선택해 주세요.");
        }
        if (form.getTeamId() == null) {
            throw new FieldValidationException("teamId", "소속 팀을 선택해 주세요.");
        }
        if (form.getAthleteStatus() == null) {
            throw new FieldValidationException("athleteStatus", "선수 상태를 선택해 주세요.");
        }
        Sport sport = sportRepository.findById(form.getSportId())
                .orElseThrow(() -> new FieldValidationException("sportId", "존재하지 않는 종목입니다."));
        Team team = teamRepository.findById(form.getTeamId())
                .orElseThrow(() -> new FieldValidationException("teamId", "존재하지 않는 팀입니다."));
        if (team.getSport() == null || !team.getSport().getSportId().equals(sport.getSportId())) {
            throw new FieldValidationException("teamId", "선택한 종목에 속한 팀이 아닙니다.");
        }
        if (form.getBirthDate() != null && form.getDebutDate() != null
                && form.getDebutDate().isBefore(form.getBirthDate())) {
            throw new FieldValidationException("debutDate", "데뷔일은 생년월일 이후여야 합니다.");
        }

        athleteOpt.get().update(sport, team, blankToNull(form.getPosition()), blankToNull(form.getGender()),
                form.getBirthDate(), form.getDebutDate(), form.getAnnualSalary(), form.getAthleteStatus());
    }

    @Override
    public List<Sport> getSports() {
        return sportRepository.findAll(Sort.by("sportId"));
    }

    @Override
    public List<Team> getTeams() {
        return teamRepository.findAllWithSport();
    }

    private static String blankToNull(String s) {
        return StringUtils.hasText(s) ? s.trim() : null;
    }
}
