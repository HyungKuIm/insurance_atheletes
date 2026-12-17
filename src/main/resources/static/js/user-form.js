// 회원 등록/수정 폼 공통 스크립트
(function () {
    // 1) 종목 선택에 따라 해당 종목의 팀만 표시
    const sportSelect = document.getElementById('sportId');
    const teamSelect = document.getElementById('teamId');
    if (sportSelect && teamSelect) {
        const filterTeams = function () {
            const sportId = sportSelect.value;
            Array.from(teamSelect.options).forEach(function (opt) {
                if (!opt.value) return;
                const match = sportId !== '' && opt.dataset.sport === sportId;
                opt.hidden = !match;
                opt.disabled = !match;
            });
            const selected = teamSelect.selectedOptions[0];
            if (selected && selected.disabled) {
                teamSelect.value = '';
            }
        };
        sportSelect.addEventListener('change', filterTeams);
        filterTeams();
    }

    // 2) (등록 화면) '선수로 등록' 체크 해제 시 선수 항목 숨김·비활성화
    const toggle = document.getElementById('athleteToggle');
    const section = document.getElementById('athleteSection');
    if (toggle && section) {
        const apply = function () {
            section.hidden = !toggle.checked;
            section.querySelectorAll('input, select').forEach(function (el) {
                el.disabled = !toggle.checked;
            });
            // 다시 켤 때 팀 필터 재적용 (disabled 상태가 위에서 풀렸으므로)
            if (toggle.checked && sportSelect) {
                sportSelect.dispatchEvent(new Event('change'));
            }
        };
        toggle.addEventListener('change', apply);
        apply();
    }
})();
