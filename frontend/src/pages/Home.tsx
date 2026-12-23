import "./Home.css";

export default function Home() {



  return (
      <div>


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
              </div>





          </main>
      </div>
  );
}


