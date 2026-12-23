import {useEffect, useState} from "react";
import { Link } from "react-router-dom";

export default function Header() {

    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    // 로그인 사용자 정보 조회
    useEffect(() => {
        fetch("/api/user/me", {
            credentials: "include"
        })
            .then(res => {
                if (res.status === 401) {
                    //window.location.href = "/login";
                    return null;
                }

                if (!res.ok) {
                    throw new Error("사용자 정보 조회");
                }

                return res.json();
            })
            .then(data => setUser(data))
            .catch(console.error)
            .finally(() => setLoading(false));
    }, []);

    // 로그인
    function login() {
        window.location.href = "/login?redirectURL=/";
    }

    // 로그아웃
    async function logout() {
        try {
            //window.location.href = "/logout";
            const res = await fetch("/logout", {
                credentials: "include",
                method: "post"
            });

            if (!res.ok) {
                throw new Error("로그아웃 실패");
            }
            setUser(null);
            //window.location.href = "/login"
        } catch (error) {
            console.error(error);
            alert("로그아웃 처리 중 오류가 발생했습니다.");
        }
    }

    return (
        <div>
            <header>
                <h1>프로운동선수 보험 서비스</h1>

                {!loading && (
                    <div>
                        {user ? (
                            <div>
                                <span>{user.username}님 환영합니다.</span>

                                <button
                                    type="button"
                                    onClick={logout}>
                                    로그아웃
                                </button>
                            </div>
                        ) : (
                            <button
                                type="button"
                                onClick={login}>
                                로그인
                            </button>
                        )}
                    </div>

                )}
            </header>
            <nav>
                <Link to="/">홈</Link>
                {" | "}
                <Link to="/products">보험상품</Link>
                {" | "}
                <Link to="/consultation">고객상담</Link>

                {user && (
                    <>
                        {" | "}
                        <Link to="/mypage">마이페이지</Link>
                    </>
                )}
            </nav>

            <hr/>
        </div>
    );
}