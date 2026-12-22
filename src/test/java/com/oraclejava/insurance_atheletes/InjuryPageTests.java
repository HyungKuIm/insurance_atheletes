package com.oraclejava.insurance_atheletes;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView.InjuryHistory;
import com.oraclejava.insurance_atheletes.dto.InjurySearchCondition;
import com.oraclejava.insurance_atheletes.entity.AccidentStatus;
import com.oraclejava.insurance_atheletes.service.InjuryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 부상/재활 목록·상세 (실제 MySQL 데이터 조회 전용) */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AdminSessionTestConfig.class)
class InjuryPageTests {

    @Autowired MockMvc mvc;
    @Autowired InjuryService injuryService;

    @Test
    void searchAppliesFilters() {
        InjurySearchCondition cond = new InjurySearchCondition();
        InjuryHistory first = injuryService.searchInjuries(cond).getContent().get(0);

        cond.setKeyword(first.injury().getAthlete().getUser().getName());
        cond.setAccidentType(first.injury().getAccidentType());
        cond.setStatus(first.injury().getInjuryStatus());
        cond.setSportId(first.injury().getAthlete().getSport().getSportId());
        assertThat(injuryService.searchInjuries(cond).getContent())
                .isNotEmpty()
                .allSatisfy(h -> {
                    assertThat(h.injury().getAccidentType()).isEqualTo(cond.getAccidentType());
                    assertThat(h.injury().getAthlete().getUser().getName()).contains(cond.getKeyword());
                    assertThat(h.injury().getAthlete().getSport().getSportId()).isEqualTo(cond.getSportId());
                });

        // 사고 유형별 건수의 합 = 전체 건수
        long byType = 0;
        for (AccidentStatus type : AccidentStatus.values()) {
            InjurySearchCondition c = new InjurySearchCondition();
            c.setAccidentType(type);
            byType += injuryService.searchInjuries(c).getTotalElements();
        }
        assertThat(byType).isEqualTo(injuryService.getStatusSummary().getTotal());
    }

    @Test
    void pagesRender() throws Exception {
        Long id = injuryService.searchInjuries(new InjurySearchCondition()).getContent().get(0).injury().getInjuryId();
        mvc.perform(get("/admin/injuries")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/injuries/" + id)));
        mvc.perform(get("/admin/injuries?status=INJURED&keyword=없는이름")).andExpect(status().isOk())
                .andExpect(content().string(containsString("검색 조건에 맞는 부상 기록이 없습니다.")));
        mvc.perform(get("/admin/injuries?status=WRONG")).andExpect(status().isOk());
        mvc.perform(get("/admin/injuries?page=999999")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/injuries/" + id + "?accidentType=MATCH&page=2")).andExpect(status().isOk())
                .andExpect(content().string(containsString("관련 보험금 청구")));
        mvc.perform(get("/admin/injuries/999999999")).andExpect(status().isNotFound());
    }
}
