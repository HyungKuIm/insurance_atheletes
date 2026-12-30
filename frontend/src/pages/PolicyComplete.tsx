import {useEffect, useState} from "react";
import {useParams, useNavigate} from "react-router-dom";
import type {PaymentInfo} from "../types/PaymentInfo.ts";

export default function PolicyComplete() {
    const { policyId } = useParams<{ policyId: string }>();
    const navigate = useNavigate();

    const [info, setInfo] = useState<PaymentInfo | null>(null);
    const [paymentMethod, setPaymentMethod] = useState("CARD");
    const [agreed, setAgreed] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    // 보험 계약 및 1회차 납부정보 조회
    useEffect(() => {
        if (!policyId) return;

        setInfo(null);
        setError("");

        fetch(`/api/policies/${policyId}/payment`, {
            credentials: "include"
        })
            .then(res => {
                if (!res.ok) {
                    throw new Error("보험 계약정보 조회 실패");
                }

                return res.json();
            })
            .then(data => setInfo(data))
            .catch(err => setError(err.message));
    }, [policyId]);

    const formatMoney = (amount: number) =>
        amount.toLocaleString("ko-KR") + "원";

    // 보험료 납부
    const handlePayment = async () => {
        if (!info || !agreed || loading) return;

        setLoading(true);
        setError("");

        try {
            const response = await fetch("/api/payment", {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    paymentId: info.paymentId,
                    paymentMethod: paymentMethod
                })
            });

            if (!response.ok) {
                const data = await response.json()
                    .catch(() => ({}));

                throw new Error(
                    data.message || "보험료 납부에 실패했습니다."
                );
            }

            navigate(
                `/payment/complete/${info.policyId}`,
                { replace: true }
            );
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "보험료 납부 중 오류가 발생했습니다."
            );
        } finally {
             setLoading(false);
        }
    };

    if (!info) {
        return (
            <div className="container py-5 text-center">
                {error || "보험 계약정보를 조회중입니다."}
            </div>
        );
    }

    const paid = info.paymentStatus === "PAID";

    return (
        <div className="container py-5"
                style={{ maxWidth: "850px" }}>

            {/*가입 신청 완료 메시지*/}
            <i className="fa-solid fa-circle-check
                            text-success display-3 mb-3">

            </i>

            <h2 className="fw-bold">
                {paid
                    ? "보험료 납부가 완료되었습니다."
                    : "보험 가입 신청이 완료되었습니다."
                }
            </h2>

            <p className="text-secondary mt-3">
                {paid
                    ? "마이페이지에서 계약정보를 확인하세요."
                    : "1회차 보험료를 납부해 주세요."}
            </p>

            {/*보험 계약정보*/}
            <div className="card shadow-sm mb-4">
                <div className="card-header bg-white py-3">
                    <h5 className="fw-bold mb-0">
                        <i className="fa-solid fa-file-contract me-2"/>
                        보험 계약정보
                    </h5>
                </div>

                <div className="card-body">
                    <table className="table align-middle mb-0">
                        <tbody>
                        <tr>
                            <th className="text-secondary w-25">
                                계약번호
                            </th>
                            <td>{info.policyNumber}</td>
                        </tr>
                        <tr>
                            <th className="text-secondary">
                                보험상품
                            </th>
                            <td>{info.productName}</td>
                        </tr>
                        <tr>
                            <th className="text-secondary">
                                보험회사
                            </th>
                            <td>{info.companyName}</td>
                        </tr>
                        <tr>
                            <th className="text-secondary">
                                계약자
                            </th>
                            <td>{info.athleteName}</td>
                        </tr>
                        <tr>
                            <th className="text-secondary">
                                보험기간
                            </th>
                            <td>{info.startDate} - {info.endDate}</td>
                        </tr>
                        <tr>
                            <th className="text-secondary">
                                납부상태
                            </th>
                            <td>
                                <span className={
                                    paid
                                        ? "badge bg-success"
                                        : "badge bg-warning text-dark"
                                }>
                                    {paid
                                        ? "납부 완료"
                                        : "보험료 납부 대기"}
                                </span>

                            </td>
                        </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            {/*1회차 보험료*/}
            <div className="card shadow-sm mb-4">
                <div className="card-header bg-white py-3">
                    <h5 className="fw-bold mb-0">
                        <i className="fa-solid fa-wallet me-2"/>
                        {info.installmentNo}회차 보험료 납부
                    </h5>
                </div>

                <div className="card-body">
                    <div className="d-flex justify-content-between
                                    align-items-center bg-light
                                    rounded p-4">
                        <span className="fw-bold">
                            {paid ? "납부 완료 금액" : "최종 납부 금액"}
                        </span>

                        <span className="fs-2 fw-bold text-primary">
                            {formatMoney(info.premiumAmount)}
                        </span>
                    </div>

                    {!paid && (
                        <>
                            <h6 className="fw-bold mt-4 mb-3">
                                결제수단 선택
                            </h6>

                            <div className="mow g-3">
                                {[
                                    {
                                        value: "CARD",
                                        label: "신용/체크 카드",
                                        icon: "fa-credit-card"
                                    },
                                    {
                                        value: "TRANSFER",
                                        label: "계좌이체",
                                        icon: "fa-building-columns"
                                    }
                                ].map(method => (
                                    <div className="col-6"
                                        key={method.value}>

                                        <button
                                            type="button"
                                            onClick={() =>
                                                setPaymentMethod(method.value)
                                            }
                                            className={`btn w-100 py-4 ${
                                                paymentMethod === method.value
                                                    ? "btn-outline-primary border-2"
                                                    : "btn-outline-secondary"
                                            }`}>
                                            <i className={
                                                `fa-solid ${method.icon} fs-3`
                                            }/>

                                            <div className="mt-2">
                                                {method.label}
                                            </div>
                                        </button>

                                    </div>
                                ))}
                            </div>

                            <div className="form-check mt-4">
                                <input
                                    type="checkbox"
                                    id="paymentAgree"
                                    className="form-check-input"
                                    checked={agreed}
                                    onChange={e =>
                                        setAgreed(e.target.checked)
                                    }
                                />
                                <label htmlFor="paymentAgree"
                                    className="form-check-label">

                                    보험료 납부 금액 및 결제 내용을
                                    확인하였습니다.

                                </label>
                            </div>
                        </>
                    )}
                </div>
            </div>

            {/*오류 메시지*/}
            {error && (
                <div className="alert alert-danger">
                    {error}
                </div>
            )}

            {/*보험료 납부 버튼*/}
            {!paid && (
                <button
                    type="button"
                    className="btn btn-primary btn-lg w-100 py-3"
                    disabled={!agreed || loading}
                    onClick={handlePayment}>

                    {loading ? (
                        <>
                            <span className="spinner-border
                                             spinner-border-sm me-2"/>
                            납부 처리 중...
                        </>
                    ) : (
                        <>
                            <i className="fa-solid fa-lock me-2"/>
                            {formatMoney(info.premiumAmount)} 납부하기
                        </>
                    )}

                </button>
            )}

            <div className="text-center mt-3">
                <button
                    type="button"
                    className="btn btn-link text-secondary"
                    onClick={() => navigate("/")}>

                    {paid ? "홈으로 이동" : "나중에 납부하기"}

                </button>
            </div>
        </div>


    )


}