import {useEffect, useState} from "react";
import {useParams, Link} from "react-router-dom";
import "./Products.css";

export default function ProductDetail() {

    const { productId } = useParams();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // 보험상품 상세정보 조회
    useEffect(() => {
        const controller = new AbortController();

        setLoading(true);
        setError("");
        setProduct(null);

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
                        disabled={!product.active}
                        onClick={() => {
                            alert("보험 가입 기능 준비중입니다.");
                        }}>
                        보험 가입하기
                    </button>
                </div>
            </div>
        </main>
    )
}