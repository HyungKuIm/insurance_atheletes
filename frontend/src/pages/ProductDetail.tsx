import {useEffect, useState} from "react";
import {
    useParams,
    Link,
    useNavigate
} from "react-router-dom";
import "./ProductDetail.css";

export default function ProductDetail() {

    const { productId } = useParams();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const navigate = useNavigate();

    // 오늘 날짜 (브라우저의 로컬 날짜 기준)
    const getToday = () => {
        const date = new Date();

        return [
            date.getFullYear(),
            String(date.getMonth() + 1).padStart(2, "0"),
            String(date.getDate()).padStart(2, "0")
        ].join("-");
    };

    // 보험가입 관련 State
    const [startDate, setStartDate] = useState(getToday);
    const [endDate, setEndDate] = useState("");
    const [agreed, setAgreed] = useState(false);

    const [submitting, setSubmitting] = useState(false);
    const [subscribeError, setSubscribeError] = useState("");

    // 보험 계약기간 계산
    const getContractDays = () => {
        if (!startDate || !endDate) {
            return 0;
        }

        const start = new Date(startDate).valueOf();
        const end = new Date(endDate).valueOf();

        const days = Math.round(
            (end - start) / (1000 * 60 * 60 * 24)
        ) + 1;

        return days > 0 ? days : 0;
    }

    // 보험상품 상세정보 조회
    useEffect(() => {
        const controller = new AbortController();

        setLoading(true);
        setError("");
        setProduct(null);
        setAgreed(false);
        setSubscribeError("");
        setStartDate(getToday());
        setEndDate("");

        fetch(`/api/product/${productId}`, {
            credentials: "include",
            signal: controller.signal
        })
            .then(res => {
                if (res.status === 404) {
                    throw new Error("존재하지 않는 보험상품입니다.");
                }

                if (!res.ok) {
                    throw new Error("보험상품 조회에 실패했습니다.");
                }

                return res.json();
            })
            .then((data => {
                setProduct(data);
            }))
            .catch(err => {
                if (err.name !== "AbortError") {
                    setError(err.message);
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            });
        // 다른 상품으로 이동하거나 화면을 벗어날 때
        // 기존 API 요청 취소
        return () => controller.abort();
    }, [productId]);

    // 금액 천 단위 구분
    const formatMoney = (amount) => {
        return Number(amount).toLocaleString("ko-KR") + "원";
    };


    // 만원 단위 표시
    const formatCoverage = (amount) => {
        if (Number(amount) % 10000 === 0) {
            return (Number(amount) / 10000).toLocaleString("ko-KR") + "만원";
        }

        return formatMoney(amount);
    }

    // 보험가입 처리
    const handleSubscribe = async () => {
        if (submitting) {
            return;
        }

        setSubscribeError("");

        // 판매 여부 확인
        if (!product?.active) {
            setSubscribeError("판매가 종료된 보험상품입니다.");
            return;
        }

        // 계약기간 검증
        if (!startDate || !endDate) {
            setSubscribeError("보험 계약기간을 선택해주세요.");
            return;
        }

        if (startDate < getToday()) {
            setSubscribeError("보험 시작일은 오늘 이후여야 합니다.");
            return;
        }

        if (endDate <= startDate) {
            setSubscribeError("보험 만료일은 시작일 이후여야 합니다.");
            return;
        }

        // 가입 동의 확인
        if (!agreed) {
            setSubscribeError("보험가입 안내사항에 동의해주세요.");
            return;
        }

        // 가입 확인
        if (!window.confirm(
            `${product.productName}에 가입하시겠습니까?`
        )) {
            return;
        }

        setSubmitting(true);

        try {
            const response = await fetch("/api/policies", {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    productId: product.productId,
                    startDate: startDate,
                    endDate: endDate
                })
            });

            // 로그인 여부 확인
            if (response.status === 401) {
                alert("로그인 후 보험에 가입할 수 있습니다.");

                const redirectURL = encodeURIComponent(
                    window.location.pathname
                );

                window.location.href =
                    `/login?redirectURL=${redirectURL}`;

                return;
            }

            const data = await response.json()
                .catch(() => ({}));

            console.log("HTTP Status:", response.status);
            console.log("Response Data:", data);

            // 선수 정보 미등록 또는 접근 권한 없음
            if (response.status === 403) {
                throw new Error(
                    data.message ||
                        "보험가입 권한을 확인해주세요."
                );
            }

            // 중복가입
            if (response.status === 409) {
                throw new Error(
                    data.message ||
                    "이미 가입한 보험상품입니다."
                );
            }

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    "보험가입 처리에 실패했습니다."
                );
            }

            // 가입 완료
            alert("보험가입이 완료되었습니다.");

            // 가입 완료 화면으로 이동
            navigate(`/policies/complete/${data.policyId}`);
            // navigate("/products");


        } catch (err) {
            setSubscribeError(
                err.message || "보험가입 중 오류가 발생했습니다."
            );

        } finally {
             setSubmitting(false);
        }
    }


    // 보장항목별 아이콘
    const coverageIcons = {
        "치료비": "fa-solid fa-stethoscope",
        "재활비": "fa-solid fa-person-walking",
        "수술비": "fa-solid fa-heart-pulse",
        "입원비": "fa-solid fa-bed",
        "소득손실": "fa-solid fa-wallet"
    };

    // 로딩 처리
    if (loading) {
        return (
            <div className="detail-message">
                보험상품 정보를 불러오는 중입니다.
            </div>
        );
    }

    // 오류 처리
    if (error || !product) {
        return (
            <div className="detail-message">
                <p>{error || "상품 정보가 없습니다."}</p>

                <Link to="/products">
                    보험상품 목록으로 돌아가기
                </Link>
            </div>
        );
    }

    return (
        <main className="product-detail-page">
            <div className="detail-container">

                {/*목록 이동*/}
                <div className="detail-navigation">
                    <Link to="/products">
                        ← 보험상품 목록
                    </Link>

                    <span>홈 / 보험상품 / 상세보기</span>
                </div>

                {/*보험상품 기본정보*/}
                <section className="detail-hero">
                    <div className="detail-hero-content">
                        <span className="detail-type">
                            {product.productType}보험
                        </span>

                        <p className="detail-company">
                            {product.companyName}
                        </p>

                        <h1>{product.productName}</h1>

                        <p className="detail-description">
                            프로운동선수를 위한 보험상품의
                            보장내용과 보험료를 확인하세요.
                        </p>

                        <div className="detail-status">
                            <span className={
                                product.active
                                    ? "status-active"
                                    : "status-inactive"
                            }>
                                {product.active
                                    ? "판매 중"
                                    : "판매 종료"}
                            </span>
                        </div>
                    </div>

                    <div className="detail-hero-price">
                        <i className="fa-solid fa-shield-halved"></i>

                        <span>기본 보험료</span>
                        <strong>
                            {formatMoney(product.basePremium)}
                        </strong>
                    </div>
                </section>

                {/*주요 보장항목*/}
                <section className="detail-section">
                    <h2>주요 보장내용</h2>
                    <p className="setion-description">
                        보험상품에서 제공하는 보장항목을 확인하세요.
                    </p>

                    <div className="coverage-grid">
                        {(product.items ?? []).map(item => (

                            <article
                                className="coverage-card"
                                key={item.coverageId}
                            >
                                <div className="coverage-icon">
                                    <i className={
                                        coverageIcons[item.coverageName]
                                        || "fa-solid fa-shield"
                                    }></i>
                                </div>

                                <h3>{item.coverageName}</h3>

                                <span>보장금액</span>

                                <strong>
                                    {formatCoverage(item.coverageAmount)}
                                </strong>
                            </article>

                        ))}

                    </div>
                </section>

                {/*보장항목 상세 테이블*/}
                <section className="detail-section">
                    <table className="coverage-table">
                        <thead>
                        <tr>
                            <th>번호</th>
                            <th>보장항목</th>
                            <th>보장금액</th>
                        </tr>
                        </thead>

                        <tbody>
                        {(product.items ?? []).map(
                            (item, index) => (
                                <tr key={item.coverageId}>
                                    <td>{index + 1}</td>
                                    <td>{item.coverageName}</td>
                                    <td>
                                        {formatMoney(
                                            item.coverageAmount
                                        )}
                                    </td>
                                </tr>
                            )
                        )}

                        {!product.items?.length && (
                            <tr>
                                <td colSpan={3}>
                                    등록된 보장항목이 없습니다.
                                </td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </section>

                {/*가입 안내사항*/}
                <section className="detail-notice">
                    <h3>보험가입 시 유의사항</h3>
                    <ul>
                        <li>
                            실제 보험료는 가입조건에 따라
                            달라질 수 있습니다.
                        </li>
                        <li>
                            보험금 지급 여부 및 지급금액은
                            보험약관에 따릅니다.
                        </li>
                        <li>
                            가입 전 상품설명서와 보험약관을
                            반드시 확인하시기 바랍니다.
                        </li>
                    </ul>
                </section>

                {/*보험가입 정보*/}
                <section className="detail-section subscribe-section">
                    <div className="subscribe-header">
                        <div className="subscribe-header-icon">
                            <i className="fa-solid fa-file-shield"></i>
                        </div>

                        <div>
                            <h2>보험 가입정보</h2>
                            <p>
                                보험 계약기간을 선택하고
                                가입을 진행해주세요
                            </p>
                        </div>
                    </div>

                    {/*보험 계약기간*/}
                    <div className="subscribe-form-grid">
                        <div className="subscribe-form-group">
                            <label htmlFor="startDate">
                                보험 시작일
                                <span className="required">*</span>
                            </label>

                            <input
                                type="date"
                                id="startDate"
                                value={startDate}
                                min={getToday()}
                                disabled={!product.active || submitting}
                                onChange={e => {
                                    setStartDate(e.target.value);
                                    setSubscribeError("");
                                }}
                            />
                        </div>

                        <div className="subscribe-form-group">
                            <label htmlFor="endDate">
                                보험 만료일
                                <span className="required">*</span>
                            </label>

                            <input
                                type="date"
                                id="endDate"
                                value={endDate}
                                min={startDate}
                                disabled={!product.active || submitting}
                                onChange={e => {
                                    setEndDate(e.target.value);
                                    setSubscribeError("");
                                }}
                            />
                        </div>
                    </div>

                    {/*보험가입 요약*/}
                    <div className="subscribe-summary">
                        <div className="subscribe-summary-row">
                            <span>보험상품</span>
                            <strong>{product.productName}</strong>
                        </div>

                        <div className="subscribe-summary-row">
                            <span>보험사</span>
                            <strong>{product.companyName}</strong>
                        </div>

                        <div className="subscribe-summary-row">
                            <span>보험 계약기간</span>
                            <strong>
                                {startDate && endDate && endDate > startDate
                                    ? `${getContractDays()}일`
                                    : "계약기간을 선택해주세요."
                                }
                            </strong>
                        </div>

                        <div className="subscribe-premium">
                            <span>월 납입 보험료</span>
                            <strong>
                                {formatMoney(product.basePremium)}
                            </strong>
                        </div>
                    </div>

                    <div className="subscribe-agreement">
                        <label>
                            <input type="checkbox"
                                checked={agreed}
                                disabled={!product.active || submitting}
                                onChange={e => {
                                    setAgreed(e.target.checked);
                                    setSubscribeError("");
                                }}
                            />

                            <span>
                                보험상품의 보장내용 및 가입 유의사항을
                                확인했으며 보험가입에 동의합니다.
                            </span>
                        </label>
                    </div>

                    {/*보험가입 오류*/}
                    {subscribeError && (
                        <div className="subscribe-error" role="alert">
                            <i className="fa-solid fa-circle-exclamation"></i>
                            <span>{subscribeError}</span>
                        </div>
                    )}

                    {/*판매 종료 안내*/}
                    {!product.active && (
                        <div className="subscribe-error">
                            현재 판매가 종료된 보험상품입니다.
                        </div>
                    )}

                </section>
                {/*가입 버튼*/}
                <div className="detail-actions">
                    <Link
                        to="/products"
                        className="detail-btn btn-outline">
                        목록으로
                    </Link>

                    <button
                        type="button"
                        className="detail-btn btn-consult"
                        disabled={!product.active}
                        onClick={() => {
                            alert("가입 상담 신청 기능 준비중입니다.");
                        }}>
                        가입 상담 신청
                    </button>

                    <button
                        type="button"
                        className="detail-btn btn-apply"
                        disabled={
                            !product.active ||
                            !agreed ||
                            !startDate ||
                            !endDate ||
                            endDate <= startDate ||
                            startDate < getToday() ||
                            submitting
                        }
                        onClick={handleSubscribe}>
                        <i className={
                            submitting
                                ? "fa-solid fa-spinner fa-spin"
                                : "fa-solid fa-shield-halved"
                        }></i>

                        {submitting
                            ? "보험가입 처리 중..."
                            : "보험 가입하기"
                        }
                    </button>
                </div>
            </div>
        </main>
    )
}