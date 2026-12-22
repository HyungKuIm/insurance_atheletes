package com.oraclejava.insurance_atheletes;

import com.oraclejava.insurance_atheletes.entity.ClaimPaymentStatus;
import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 청구 심사 결과 입력과 지급 처리. 실제 MySQL 데이터를 사용하며 변경은 모두 롤백된다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AdminSessionTestConfig.class)
@Transactional
class ClaimReviewTests {

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;

    Claims claim;
    String url;

    @BeforeEach
    void setUp() {
        claim = find(ClaimStatus.REJECTED);
        url = "/admin/claims/" + claim.getClaimId() + "/review";
    }

    @Test
    void approveThenBackToReviewing() throws Exception {
        mvc.perform(post(url + "?status=REJECTED&page=2").param("reviewResult", "APPROVED").param("approvedAmount", "1000"))
                .andExpect(redirectedUrl("/admin/claims/" + claim.getClaimId() + "?status=REJECTED&page=2"))
                .andExpect(flash().attributeExists("message"));
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(claim.getApprovedAmount()).isEqualByComparingTo("1000");
        assertThat(claim.getRejectionReason()).isNull();

        mvc.perform(post(url).param("reviewResult", "REVIEWING")).andExpect(status().is3xxRedirection());
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.REVIEWING);
        assertThat(claim.getApprovedAmount()).isNull();
    }

    @Test
    void rejectStoresReasonAndZeroAmount() throws Exception {
        mvc.perform(post(url).param("reviewResult", "REJECTED").param("rejectionReason", " 진단서 보완 필요 "))
                .andExpect(status().is3xxRedirection());
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.REJECTED);
        assertThat(claim.getApprovedAmount()).isEqualByComparingTo("0");
        assertThat(claim.getRejectionReason()).isEqualTo("진단서 보완 필요");
    }

    @Test
    void invalidInputRedisplaysFormWithoutSaving() throws Exception {
        String overMax = claim.getMaxApprovableAmount().add(BigDecimal.ONE).toBigInteger().toString();
        mvc.perform(post(url).param("reviewResult", "APPROVED").param("approvedAmount", overMax))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("reviewForm", "approvedAmount"))
                .andExpect(content().string(containsString("data-invalid=\"true\"")))
                .andExpect(content().string(containsString("value=\"" + overMax + "\"")));
        mvc.perform(post(url).param("reviewResult", "APPROVED").param("approvedAmount", "0"))
                .andExpect(model().attributeHasFieldErrors("reviewForm", "approvedAmount"));
        mvc.perform(post(url).param("reviewResult", "REJECTED").param("rejectionReason", " "))
                .andExpect(model().attributeHasFieldErrors("reviewForm", "rejectionReason"));
        mvc.perform(post(url).param("reviewResult", "PAID"))
                .andExpect(model().attributeHasFieldErrors("reviewForm", "reviewResult"));
        mvc.perform(post(url))
                .andExpect(model().attributeHasFieldErrors("reviewForm", "reviewResult"));
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.REJECTED);
    }

    @Test
    void paidClaimIsLocked() throws Exception {
        Claims paid = find(ClaimStatus.PAID);
        mvc.perform(get("/admin/claims/" + paid.getClaimId()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("id=\"claimReviewForm\""))));
        mvc.perform(post("/admin/claims/" + paid.getClaimId() + "/review")
                        .param("reviewResult", "REJECTED").param("rejectionReason", "x"))
                .andExpect(flash().attributeExists("errorMessage"));
        em.flush();
        em.refresh(paid);
        assertThat(paid.getClaimStatus()).isEqualTo(ClaimStatus.PAID);
    }

    @Test
    void approvedClaimIsPaidOnlyOnce() throws Exception {
        String detail = "/admin/claims/" + claim.getClaimId();
        mvc.perform(post(url).param("reviewResult", "APPROVED").param("approvedAmount", "1000"));
        reload();
        mvc.perform(get(detail)).andExpect(content().string(containsString("id=\"claimPayment\"")));

        String today = LocalDate.now().toString();
        mvc.perform(post(detail + "/pay").param("paymentDate", today)).andExpect(flash().attributeExists("message"));
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.PAID);
        assertThat(claim.getClaimPay()).singleElement().satisfies(p -> {
            assertThat(p.getPaymentAmount()).isEqualByComparingTo("1000");
            assertThat(p.getPaymentDate()).isEqualTo(LocalDate.now().atStartOfDay());
            assertThat(p.getPaymentStatus()).isEqualTo(ClaimPaymentStatus.PAID);
        });

        mvc.perform(post(detail + "/pay").param("paymentDate", today)).andExpect(flash().attributeExists("errorMessage"));
        reload();
        assertThat(claim.getClaimPay()).hasSize(1);
        mvc.perform(get(detail)).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("id=\"claimPayment\""))));
    }

    @Test
    void paymentRejectedWhenNotApprovedOrBadDate() throws Exception {
        String pay = "/admin/claims/" + claim.getClaimId() + "/pay";
        mvc.perform(post(pay).param("paymentDate", LocalDate.now().toString()))
                .andExpect(flash().attributeExists("errorMessage"));   // 반려 상태

        mvc.perform(post(url).param("reviewResult", "APPROVED").param("approvedAmount", "1000"));
        for (String date : new String[]{"", LocalDate.now().plusDays(1).toString(),
                claim.getClaimDate().toLocalDate().minusDays(1).toString()}) {
            mvc.perform(post(pay).param("paymentDate", date)).andExpect(flash().attributeExists("errorMessage"));
        }
        reload();
        assertThat(claim.getClaimStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(claim.getClaimPay()).isEmpty();
    }

    private Claims find(ClaimStatus status) {
        return em.createQuery("select c from Claims c where c.claimStatus = :s order by c.claimId", Claims.class)
                .setParameter("s", status).setMaxResults(1).getSingleResult();
    }

    /** DB에 반영된 값으로 다시 읽기 */
    private void reload() {
        em.flush();
        em.clear();
        claim = em.find(Claims.class, claim.getClaimId());
    }
}
