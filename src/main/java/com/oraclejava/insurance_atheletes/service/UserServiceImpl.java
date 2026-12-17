package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.UserCreateForm;
import com.oraclejava.insurance_atheletes.dto.UserUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.entity.Team;
import com.oraclejava.insurance_atheletes.entity.User;
import com.oraclejava.insurance_atheletes.exception.DeleteNotAllowedException;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.AthleteRepository;
import com.oraclejava.insurance_atheletes.repository.SportRepository;
import com.oraclejava.insurance_atheletes.repository.TeamRepository;
import com.oraclejava.insurance_atheletes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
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
    private final PasswordEncoder passwordEncoder;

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

        AthleteRefs refs = validateAthleteFields(form);
        athleteOpt.get().update(refs.sport(), refs.team(), blankToNull(form.getPosition()),
                blankToNull(form.getGender()), form.getBirthDate(), form.getDebutDate(),
                form.getAnnualSalary(), form.getAthleteStatus());
    }

    @Override
    @Transactional
    public Long createUser(UserCreateForm form) {
        String email = form.getEmail().trim();
        if (userRepository.existsByEmail(email)) {
            throw new FieldValidationException("email", "이미 사용 중인 이메일입니다.");
        }
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            throw new FieldValidationException("passwordConfirm", "비밀번호가 일치하지 않습니다.");
        }
        // 선수 항목 검증을 저장 전에 끝내서, 실패 시 회원만 저장되는 일이 없게 한다
        AthleteRefs refs = form.isAthlete() ? validateAthleteFields(form) : null;

        User user = userRepository.save(User.create(form.getName().trim(), email,
                passwordEncoder.encode(form.getPassword()), blankToNull(form.getPhone()),
                form.getRole(), form.getStatus()));

        if (refs != null) {
            athleteRepository.save(Athlete.create(user, refs.sport(), refs.team(),
                    blankToNull(form.getPosition()), blankToNull(form.getGender()),
                    form.getBirthDate(), form.getDebutDate(), form.getAnnualSalary(),
                    form.getAthleteStatus()));
        }
        return user.getUserId();
    }

    private record AthleteRefs(Sport sport, Team team) {
    }

    /** 선수 항목의 필수값·종목/팀 일치·날짜 순서 검증 (등록·수정 공통) */
    private AthleteRefs validateAthleteFields(UserUpdateForm form) {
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
        return new AthleteRefs(sport, team);
    }

    @Override
    public List<String> getDeleteBlockers(Long userId) {
        List<String> blockers = new ArrayList<>();
        addBlocker(blockers, "보험 계약", userRepository.countInsurancePolicies(userId));
        addBlocker(blockers, "부상 기록", userRepository.countInjuries(userId));
        addBlocker(blockers, "상담 이력", userRepository.countConsultations(userId));
        addBlocker(blockers, "이탈방지 조치 담당", userRepository.countRetentionActionsAsManager(userId));
        return blockers;
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = getUser(userId);

        List<String> blockers = getDeleteBlockers(userId);
        if (!blockers.isEmpty()) {
            throw new DeleteNotAllowedException(
                    "연관 데이터가 있어 삭제할 수 없습니다: " + String.join(", ", blockers));
        }

        // athletes.user_id → users FK 이므로 선수 정보를 먼저 삭제
        athleteRepository.findByUserIdWithTeamAndSport(userId).ifPresent(athleteRepository::delete);
        userRepository.delete(user);
        try {
            // 위에서 확인하지 못한 FK(신규 테이블 등)에 걸리면 여기서 예외 → 트랜잭션 롤백
            userRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DeleteNotAllowedException("다른 데이터에서 참조 중인 회원이라 삭제할 수 없습니다.");
        }
    }

    private static void addBlocker(List<String> blockers, String label, long count) {
        if (count > 0) {
            blockers.add(label + " " + count + "건");
        }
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
