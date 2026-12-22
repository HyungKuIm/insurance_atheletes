package com.oraclejava.insurance_atheletes;

import com.oraclejava.insurance_atheletes.entity.Injuries;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import com.oraclejava.insurance_atheletes.entity.RehabilitationStatus;
import com.oraclejava.insurance_atheletes.repository.RehabilitationRecordsRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 재활 기록 등록·수정과 부상 상태 변경. 실제 MySQL 데이터를 사용하며 변경은 모두 롤백된다. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AdminSessionTestConfig.class)
@Transactional
class RehabilitationTests {

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired RehabilitationRecordsRepository rehabRepository;

    final String today = LocalDate.now().toString();
    Injuries injury;
    String base;

    @BeforeEach
    void setUp() {
        injury = em.createQuery("select i from Injuries i order by i.injuryId", Injuries.class)
                .setMaxResults(1).getSingleResult();
        base = "/admin/injuries/" + injury.getInjuryId();
    }

    @Test
    void createInProgressIgnoresReturnDate() throws Exception {
        int before = records().size();
        mvc.perform(get(base + "/rehabilitations/new")).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"" + today + "\"")));
        mvc.perform(form(base + "/rehabilitations/new?status=RECOVERED&page=2", "IN_PROGRESS", "50")
                        .param("actualReturnDate", today))
                .andExpect(redirectedUrl(base + "?status=RECOVERED&page=2"))
                .andExpect(flash().attributeExists("message"));
        List<RehabilitationRecords> after = records();
        assertThat(after).hasSize(before + 1);
        RehabilitationRecords created = after.get(0);
        assertThat(created.getTreatmentDate()).isEqualTo(LocalDate.now());
        assertThat(created.getTreatmentType()).isEqualTo("근력 운동");
        assertThat(created.getRecoveryProgress()).isEqualTo(50);
        assertThat(created.getHospital()).isNull();
        assertThat(created.getNotes()).isNull();
        assertThat(created.getActualReturnDate()).isNull();
    }

    @Test
    void editToCompleted() throws Exception {
        Long id = records().get(0).getRehabilitationId();
        String url = base + "/rehabilitations/" + id + "/edit";
        mvc.perform(get(url)).andExpect(status().isOk());
        mvc.perform(form(url, "COMPLETED", "100").param("actualReturnDate", today).param("treatmentCost", "30000"))
                .andExpect(status().is3xxRedirection());
        RehabilitationRecords edited = records().get(0);
        assertThat(edited.getRehabilitationId()).isEqualTo(id);
        assertThat(edited.getRehabilitationStatus()).isEqualTo(RehabilitationStatus.COMPLETED);
        assertThat(edited.getActualReturnDate()).isEqualTo(LocalDate.now());
        assertThat(edited.getTreatmentCost()).isEqualByComparingTo("30000");
    }

    @Test
    void invalidInputIsNotSaved() throws Exception {
        int before = records().size();
        String url = base + "/rehabilitations/new";
        String beforeInjury = injury.getInjuryDate().toLocalDate().minusDays(1).toString();
        expectError(form(url, "IN_PROGRESS", "101"), "recoveryProgress");
        expectError(form(url, "COMPLETED", "100"), "actualReturnDate");
        expectError(form(url, "COMPLETED", "90").param("actualReturnDate", today), "recoveryProgress");
        expectError(form(url, "COMPLETED", "100").param("actualReturnDate", beforeInjury), "actualReturnDate");
        expectError(form(url, "IN_PROGRESS", "10").param("hospitalId", "999999"), "hospitalId");
        expectError(post(url).param("treatmentDate", beforeInjury).param("treatmentType", "x")
                .param("recoveryProgress", "10").param("expectedReturnDate", today)
                .param("rehabilitationStatus", "IN_PROGRESS"), "treatmentDate");
        assertThat(records()).hasSize(before);
    }

    @Test
    void recordOfAnotherInjuryIsNotFound() throws Exception {
        Long other = em.createQuery("select max(r.rehabilitationId) from RehabilitationRecords r", Long.class).getSingleResult();
        mvc.perform(get(base + "/rehabilitations/" + other + "/edit")).andExpect(status().isNotFound());
        mvc.perform(form(base + "/rehabilitations/" + other + "/edit", "IN_PROGRESS", "10")).andExpect(status().isNotFound());
    }

    @Test
    void changeInjuryStatus() throws Exception {
        InjuryStatus target = injury.getInjuryStatus() == InjuryStatus.IN_TREATMENT ? InjuryStatus.INJURED : InjuryStatus.IN_TREATMENT;
        mvc.perform(post(base + "/status").param("newStatus", target.name()).param("status", "RECOVERED"))
                .andExpect(flash().attributeExists("message"));
        em.flush();
        em.refresh(injury);
        assertThat(injury.getInjuryStatus()).isEqualTo(target);
        mvc.perform(post(base + "/status").param("newStatus", target.name())).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(post(base + "/status")).andExpect(flash().attributeExists("errorMessage"));
        mvc.perform(get(base)).andExpect(status().isOk());
    }

    private MockHttpServletRequestBuilder form(String url, String status, String progress) {
        return post(url).param("treatmentDate", today).param("treatmentType", " 근력 운동 ")
                .param("recoveryProgress", progress).param("expectedReturnDate", today)
                .param("rehabilitationStatus", status).param("notes", " ");
    }

    private void expectError(MockHttpServletRequestBuilder request, String field) throws Exception {
        mvc.perform(request).andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", field));
    }

    private List<RehabilitationRecords> records() {
        em.flush();
        em.clear();
        return rehabRepository.findByInjuryId(injury.getInjuryId());
    }
}
