package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(unique = true)
    private String email;

    private String password;

    @Column(length = 100)
    private String name;

    @Column(length = 100)
    private String phone;

    @Column(length = 50)
    private String role;

    @Column(length = 30)
    private String status;

    @Column(name = "create_at")
    private LocalDateTime createAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @OneToMany(mappedBy = "user")
    private List<Athlete> athletes = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<Action> actions = new ArrayList<>();

    /** 관리자 화면에서의 회원 등록. password는 해시된 값이어야 한다. */
    public static User create(String name, String email, String encodedPassword, String phone,
                              String role, String status) {
        User user = new User();
        user.name = name;
        user.email = email;
        user.password = encodedPassword;
        user.phone = phone;
        user.role = role;
        user.status = status;
        user.createAt = LocalDateTime.now();
        return user;
    }

    /** 관리자 화면에서의 회원 정보 수정 (비밀번호·가입일·최근 로그인은 대상 아님) */
    public void update(String name, String email, String phone, String role, String status) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = status;
    }

    /** 로그인 성공 시 최근 로그인 시각 기록 */
    public void recordLogin() {
        this.lastLoginAt = LocalDateTime.now();
    }
}
