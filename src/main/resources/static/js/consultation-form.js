// 상담 등록/수정 폼 공통 스크립트
(function () {
    // 상담 내용 글자 수
    const content = document.getElementById('content');
    const count = document.getElementById('contentCount');
    if (content && count) {
        const update = function () { count.textContent = content.value.length; };
        content.addEventListener('input', update);
        update();
    }

    // 만족도는 '상담 완료'일 때만 표시·전송 (서버도 완료가 아니면 저장하지 않음)
    const status = document.getElementById('consultationStatus');
    const group = document.getElementById('satisfactionGroup');
    if (status && group) {
        const apply = function () {
            const completed = status.value === 'COMPLETED';
            group.hidden = !completed;
            group.querySelectorAll('input').forEach(function (el) { el.disabled = !completed; });
        };
        status.addEventListener('change', apply);
        apply();
    }
})();
