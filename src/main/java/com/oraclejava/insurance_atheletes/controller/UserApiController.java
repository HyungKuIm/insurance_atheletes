package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.config.LoginUser;
import com.oraclejava.insurance_atheletes.dto.SessionUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserApiController {

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@LoginUser SessionUser user) {
        if (user == null) {
            return  ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                            .body(
                    Map.of(
                    "message", "로그인이 필요합니다."
            ));
        }
        return  ResponseEntity.ok(
                Map.of(
                "username", user.name(),
                "role", user.role()
        ));
    }
}
