package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.AthleteListRow;
import com.oraclejava.insurance_atheletes.dto.AthleteSearchCondition;
import com.oraclejava.insurance_atheletes.dto.PageNav;
import com.oraclejava.insurance_atheletes.entity.AthleteStatus;
import com.oraclejava.insurance_atheletes.service.AthleteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/** 프로선수 관리 (URL은 프로젝트 표기에 맞춰 'atheletes') */
@Controller
@RequestMapping("/admin/atheletes")
@RequiredArgsConstructor
public class AthleteController {

    private final AthleteService athleteService;

    /**
     * 프로선수 목록. 검색 조건: sportId, status, keyword(선수명 또는 소속팀), page.
     * 잘못된 조건 값(존재하지 않는 상태 등)은 BindingResult로 받아 무시하고 전체 조건으로 조회한다.
     */
    @GetMapping
    public String list(@ModelAttribute("cond") AthleteSearchCondition cond,
                       BindingResult bindingResult,
                       HttpServletRequest request,
                       Model model) {
        Page<AthleteListRow> athletes = athleteService.searchAthletes(cond);
        PageNav nav = PageNav.of(athletes, request);

        if (PageNav.isOutOfRange(athletes, cond.getPage())) {
            return "redirect:" + nav.url(athletes.getTotalPages());
        }

        model.addAttribute("athletes", athletes);
        model.addAttribute("nav", nav);
        model.addAttribute("sports", athleteService.getSports());
        model.addAttribute("athleteStatuses", AthleteStatus.values());
        return "admin/athletes/list";
    }

    /**
     * 선수 상세 통합 화면. 목록의 검색 조건(cond)은 '목록' 버튼 복귀용으로만 받는다.
     */
    @GetMapping("/{athleteId}")
    public String detail(@PathVariable Long athleteId,
                         @ModelAttribute("cond") AthleteSearchCondition cond,
                         BindingResult bindingResult,
                         Model model) {
        model.addAttribute("d", athleteService.getAthleteDetail(athleteId));
        return "admin/athletes/detail";
    }
}
