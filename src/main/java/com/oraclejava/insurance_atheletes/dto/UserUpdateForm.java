package com.oraclejava.insurance_atheletes.dto;

import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import com.oraclejava.insurance_atheletes.entity.User;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 회원 정보 수정 폼. 선수 항목(sportId 이하)은 선수로 등록된 회원일 때만 사용된다.
 */
@Getter
@Setter
public class UserUpdateForm {

    /** 권한 코드 → 화면 표시명 */
    public static final Map<String, String> ROLES = new LinkedHashMap<>();
    /** 회원 상태 코드 → 화면 표시명 */
    public static final Map<String, String> USER_STATUSES = new LinkedHashMap<>();

    static {
        ROLES.put("ROLE_USER", "일반");
        ROLES.put("ROLE_ADMIN", "관리자");

        USER_STATUSES.put("ACTIVE", "활성");
        USER_STATUSES.put("INACTIVE", "비활성");
        USER_STATUSES.put("SUSPENDED", "정지");
    }

    // ---- 회원 정보 ----
    @NotBlank(message = "이름을 입력해 주세요.")
    @Size(max = 100, message = "이름은 100자 이내로 입력해 주세요.")
    private String name;

    @NotBlank(message = "이메일을 입력해 주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 255, message = "이메일은 255자 이내로 입력해 주세요.")
    private String email;

    @Pattern(regexp = "^$|^[0-9\\-]{9,20}$", message = "연락처는 숫자와 '-'만 입력해 주세요. (예: 010-1234-5678)")
    private String phone;

    @NotBlank(message = "권한을 선택해 주세요.")
    @Pattern(regexp = "ROLE_USER|ROLE_ADMIN", message = "올바른 권한이 아닙니다.")
    private String role;

    @NotBlank(message = "상태를 선택해 주세요.")
    @Pattern(regexp = "ACTIVE|INACTIVE|SUSPENDED", message = "올바른 상태가 아닙니다.")
    private String status;

    // ---- 선수 정보 (필수 여부는 서비스에서 선수 회원일 때만 검사) ----
    private Long sportId;

    private Long teamId;

    @Size(max = 100, message = "포지션은 100자 이내로 입력해 주세요.")
    private String position;

    @Pattern(regexp = "^$|M|F", message = "올바른 성별이 아닙니다.")
    private String gender;

    @Past(message = "생년월일은 오늘 이전이어야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @PastOrPresent(message = "데뷔일은 오늘 이후일 수 없습니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate debutDate;

    @PositiveOrZero(message = "연봉은 0 이상이어야 합니다.")
    @Digits(integer = 13, fraction = 2, message = "연봉 형식이 올바르지 않습니다.")
    private BigDecimal annualSalary;

    private AthleteStatus athleteStatus;

    public static UserUpdateForm from(User user, Athlete athlete) {
        UserUpdateForm form = new UserUpdateForm();
        form.name = user.getName();
        form.email = user.getEmail();
        form.phone = user.getPhone();
        form.role = user.getRole();
        form.status = user.getStatus();

        if (athlete != null) {
            form.sportId = athlete.getSport() != null ? athlete.getSport().getSportId() : null;
            form.teamId = athlete.getTeam() != null ? athlete.getTeam().getTeamId() : null;
            form.position = athlete.getPosition();
            form.gender = athlete.getGender();
            form.birthDate = athlete.getBirthDate();
            form.debutDate = athlete.getDebutDate();
            // 510000000.00 → 510000000 (stripTrailingZeros만 쓰면 5.1E+8로 표시되므로 plain string으로 재생성)
            form.annualSalary = athlete.getAnnualSalary() != null
                    ? new BigDecimal(athlete.getAnnualSalary().stripTrailingZeros().toPlainString()) : null;
            form.athleteStatus = athlete.getStatus();
        }
        return form;
    }
}
