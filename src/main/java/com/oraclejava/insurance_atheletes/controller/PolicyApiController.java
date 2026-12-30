package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.config.LoginUser;
import com.oraclejava.insurance_atheletes.dto.PaymentInfoResponse;
import com.oraclejava.insurance_atheletes.dto.PolicySubscribeRequest;
import com.oraclejava.insurance_atheletes.dto.SessionUser;
import com.oraclejava.insurance_atheletes.entity.Policies;
import com.oraclejava.insurance_atheletes.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyApiController {

    private final PolicyService policyService;

    @PostMapping
    public ResponseEntity<?> subscribePolicy(
            @Valid @RequestBody PolicySubscribeRequest request,
            @LoginUser SessionUser loginUser) {
        if (loginUser == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "로그인이 필요합니다."
                    ));
        }

        Long policyId = policyService.subscribePolicy(
                loginUser.athleteId(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "policyId", policyId,
                        "message", "보험 가입이 완료되었습니다"
                ));
    }

    @GetMapping("/{policyId}/payment")
    public ResponseEntity<?> getPaymentInfo(@PathVariable("policyId") Long policyId,
                                            @LoginUser SessionUser loginUser) {
        if (loginUser == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "로그인이 필요합니다."
                    ));
        }

//        Policies policies = policyService.getPolicy(policyId);
        PaymentInfoResponse response =
                policyService.getPaymentInfo(
                        policyId,
                        loginUser.athleteId()
                );
        return ResponseEntity.ok(response);

    }
}
