import {useEffect, useState} from "react";
import { Link } from "react-router-dom";
import "./Products.css";

export default function Products() {

    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // 보험상품 목록 조회
    useEffect(() => {
        fetch("/api/product", {
            credentials: "include"
        })
            .then(res => {
                if (!res.ok) {
                    throw new Error("보험상품 조회 실패");
                }
                return res.json();
            })
            .then(data => {
                setProducts(data);
            })
            .catch((err => {
                setError(err.message);
            }))
            .finally(() => {
                setLoading(false);
            });
    }, []);

    // 보험료 출력 형식
    const formatPremium = (premium) => {
        return Number(premium).toLocaleString(("ko-KR"));
    };

    return (
        <main className="products-page">
            {/*상단 배너*/}
            <section className="products-banner">
                <span>SPORTS INSURANCE</span>
                <h1>당신의 도전, 우리가 지켜드립니다.</h1>
                <p>
                    프로운동선수를 위한 맞춤형 보험상품을
                    만나보세요
                </p>
            </section>

            <section className="products-container">
                <div className="products-heading">
                    <h2>보험상품 안내</h2>
                    <span>
                        총 {products.length}개의 상품
                    </span>
                </div>

                {loading && (
                    <p className="product-message">
                        보험상품을 불러오는 중입니다.
                    </p>
                )}

                {error && (
                    <p className="product-message error">
                        {error}
                    </p>
                )}

                {!loading && !error &&
                    products.length === 0 && (
                        <p className="product-message">
                            해당 보험상품이 없습니다.
                        </p>
                    )}

                {/*보험상품 목록*/}
                <div className="product-grid">
                    {products.map(product => (
                        <article
                            className="product-card"
                            key={product.productId}>
                            <div className="product-card-top">
                                <span className="product-type">
                                    {product.productType}
                                </span>

                                <span className="product-status">
                                    가입 가능
                                </span>
                            </div>

                            <p className="company-name">
                                {product.companyName}
                            </p>

                            <h3 className="product-name">
                                {product.productName}
                            </h3>

                            <div className="product-premium">
                                <span>기본 보험료</span>
                                <strong>
                                    {formatPremium(product.basePremium)}
                                    <small>원</small>
                                </strong>
                            </div>

                            <Link
                                to={`/products/${product.productId}`}
                                className="product-detail-btn"
                            >
                                상품 상세보기
                            </Link>
                        </article>
                    ))}
                </div>
            </section>
        </main>
    );
}