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

    /** 관리자 화면에서의 회원 정보 수정 (비밀번호·가입일·최근 로그인은 대상 아님) */
    public void update(String name, String email, String phone, String role, String status) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = status;
    }
}
