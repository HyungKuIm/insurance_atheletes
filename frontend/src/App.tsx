import { useEffect, useState } from 'react';

import "./App.css";

export default function App() {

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

          <hr/>

          <nav>
              <a href="/">홈</a>
              {" | "}
              <a href="/products">보험상품</a>
              {" | "}
              <a href="/consultation">고객상담</a>

              {user && (
                  <>
                      {" | "}
                      <a href="/mypage">마이페이지</a>
                  </>
              )}
          </nav>

          <main className="videoWrap">
              <video className="backgroundVideo"
                    src="/app/assets/home_1.mp4"
                     autoPlay
                     muted
                     loop
                     playsInline
              />

              <div className="videoOverlay"></div>
              <div className="videoContent">
                  <h1>프로운동선수 부상 보험</h1>

                  <p>
                      선수들의 안전한 경기 활동과
                      성공적인 재활 및 복귀를 지원합니다.

                  </p>

                  {user && (
                      <div>
                          <p>사용자: {user.username}</p>
                          <p>권한: {user.role}</p>
                      </div>
                  )}
              </div>





          </main>
      </div>
  );
}


