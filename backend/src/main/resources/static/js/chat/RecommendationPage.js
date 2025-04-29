import React, { useState, useEffect } from "react";

// 순서도에 맞게 트리 구조 업데이트
const tree = {
  "어떤 장소가 좋나요?": {
    실외: {
      "어떤 하루를 보내고 싶나요?": {
        "여유있는 하루": {
          "어떤것이 더 좋나요?": {
            물: {
              "어떤 활동이 더 좋나요?": {
                일광욕: "해수욕장",
                산책: "저수지",
              },
            },
            나무: {
              "어떤 향이 더 좋나요?": {
                "숲속의 우디향": "산림욕장",
                "푸릇푸릇한 풀향": "공원",
              },
            },
          },
        },
        "신나는 하루": {
          "어디가 좋나요?": {
            "강아지가 많은 곳": "반려견놀이터",
            "사람이 많은 곳": {
              "어떤 감정을 느끼고 싶나요?": {
                "설레는 느낌": {
                  "어떤 활동이 좋나요?": {
                    "크고 할 것 많은 곳": "테마파크",
                    "작지만 알찬 곳": "유원지",
                  },
                },
                "여행가는 느낌": "관광지",
              },
            },
          },
        },
      },
    },
    실내: {
      "어떤 하루를 보내고 싶나요?": {
        "여유있는 하루": {
          "어떤것이 더 좋나요?": {
            일박이일: "펜션",
            당일치기: {
              "어떤 것이 더 좋나요?": {
                "오늘은 댕댕이를 위한 날": "애견스파",
                "댕댕이랑 노는 날": "찜질방",
              },
            },
          },
        },
        "신나는 하루": {
          "어떤게 더 좋나요?": {
            "인생샷 찍기": {
              "어떤 게 더 좋나요?": {
                "피드용 사진": "애견사진관",
                "스토리용 사진": "애견동반파티룸",
              },
            },
            "브이로그 찍기": {
              "어떤 것이 더 좋나요?": {
                "지상에서 놀기": "애견카페",
                "물에서 놀기": "실내수영장",
              },
            },
          },
        },
      },
    },
  },
};

// 결과 데이터 오류 수정 및 내용 보완
const resultData = {
  해수욕장: {
    img: process.env.PUBLIC_URL + "/img/propose_1.png",
    desc: "햇살 가득한 바닷가에서 멍멍이와 일광욕을 즐겨보세요!",
    info: "모래사장에서는 리드줄을 꼭 챙기세요.",
  },
  저수지: {
    img: process.env.PUBLIC_URL + "/img/propose_2.png",
    desc: "넓은 저수지 주변 산책로에서 조용한 산책을 즐겨요.",
    info: "자전거도로가 있는 곳은 사람과 함께 이용하는 점을 주의하세요",
  },
  산림욕장: {
    img: process.env.PUBLIC_URL + "/img/propose_3.png",
    desc: "맑은 공기 가득한 숲에서 힐링타임을 즐겨요.",
    info: "벌레 퇴치제와 간식, 물은 필수로 챙겨주세요.",
  },
  공원: {
    img: process.env.PUBLIC_URL + "/img/propose_4.png",
    desc: "자연을 느낄 수 있는 가까운 공원에서 가볍게 산책해요.",
    info: "잔디밭에서 뛰놀기 좋아요! 배변봉투는 꼭 챙기세요.",
  },

  반려견놀이터: {
    img: process.env.PUBLIC_URL + "/img/propose_5.png", // 경로만 전달
    desc: "리드줄 없이 뛰어놀 수 있는 자유로운 공간!",
    info: "강아지가 마음껏 놀 수 있는 넓은 공간이에요.",
  },

  테마파크: {
    img: process.env.PUBLIC_URL + "/img/propose_6.png",
    desc: "댕댕이랑랑 특별한 추억을 남기고 싶다면 여기!",
    info: "테마파크에서 사진을 여러장 남겨보세요.",
  },
  유원지: {
    img: process.env.PUBLIC_URL + "/img/propose_7.png",
    desc: "사람도 강아지도 신나는 레저 공간이에요!",
    info: "주말엔 사람이 많으니 평일 방문을 추천해요.",
  },
  관광지: {
    img: process.env.PUBLIC_URL + "/img/propose_8.png",
    desc: "춘천의 강변을 따라 산책하며 힐링해요.",
    info: "물놀이나 보트도 가능한지 확인해보세요.",
  },
  펜션: {
    img: process.env.PUBLIC_URL + "/img/propose_9.png",
    desc: "펜션에서 바베큐를 즐겨요",
    info: "마당에서는 뛰어놀고 잠도 댕댕이와 함께 자요",
  },
  애견스파: {
    img: process.env.PUBLIC_URL + "/img/propose_10.png",
    desc: "미용과 힐링이 함께하는 럭셔리 애견 스파에요",
    info: "예약은 필수로 반려견의 피부 상태에 따라 상담 할 수 있어요.",
  },
  찜질방: {
    img: process.env.PUBLIC_URL + "/img/propose_11.png",
    desc: "색다른 장소에서 반려견과 함께 쉬어가세요",
    info: "아직은 경기도와 서울에서만 강아지와 동반입장이 가능한 찜질방이 있어요.",
  },
  애견사진관: {
    img: process.env.PUBLIC_URL + "/img/propose_12.png",
    desc: "항상 갖고다닐 강아지 고양이 증명사진을 찍어보세요",
    info: "특별한 반려동물 증명사진을 찍어보세요.",
  },
  애견동반파티룸: {
    img: process.env.PUBLIC_URL + "/img/propose_13.png",
    desc: "귀엽고 감성 넘치는 테마룸에서 인생샷 찰칵!",
    info: "촬영 소품이나 간식도 함께 준비해보세요.",
  },
  애견카페: {
    img: process.env.PUBLIC_URL + "/img/propose_14.png",
    desc: "다양한 친구들과 어울릴 수 있는 애견카페에요!",
    info: "카페 규칙을 잘 숙지하고 가는 것이 중요해요.",
  },
  실내수영장: {
    img: process.env.PUBLIC_URL + "/img/propose_15.png",
    desc: "실내에서 안전하게 즐기는 멍멍이 수영타임을 가져보세요",
    info: "겨울이여도 따듯한 실내에서 수영을 즐길 수 있어요!",
  },
};

const ChatbotFlow = () => {
  const [currentPage, setCurrentPage] = useState(0);
  const [currentNode, setCurrentNode] = useState(tree);
  const [question, setQuestion] = useState("어떤 장소가 좋나요?");
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [apiData, setApiData] = useState(null); // API 데이터 상태 추가

  const handlePageChange = (pageNumber) => {
    if (pageNumber >= 0 && pageNumber < apiData.totalPages) {
      setCurrentPage(pageNumber);
    }
  };

  const fetchData = async (category, number, page) => {
    try {
      const url = `/api/localInfo?category=${encodeURIComponent(
        category
      )}&number=${number}&page=${page}`;
      const response = await fetch(url);

      if (!response.ok) {
        throw new Error(`Network response was not ok: ${response.statusText}`);
      }

      // 응답이 HTML이라면 에러를 발생시킴
      const text = await response.text();
      if (text.startsWith("<html>")) {
        throw new Error("HTML response received instead of JSON");
      }

      const data = JSON.parse(text); // JSON 형식으로 파싱
      console.log(data);

      setApiData(data);
    } catch (error) {
      console.error("데이터 불러오기 실패:", error);
    }
  };

  const handleRegionClick = (region) => {
    const lastResultEntry = history.findLast((entry) => entry.result);
    if (!lastResultEntry) return;

    const category = lastResultEntry.result;
    const number = 0; // 기본값
    const page = 0; // 기본값

    console.log(`선택한 지역: ${region}, 장소 카테고리: ${category}`);

    fetchData(`${category}_${region}`, number, page); // 예: "반려견놀이터_서울특별시"
  };

  const handleClick = (option) => {
    setLoading(true);

    // 애니메이션 효과를 위한 타임아웃
    setTimeout(() => {
      const next = currentNode[question][option];

      if (typeof next === "string") {
        // 결과를 찾았을 때
        setHistory((prev) => [...prev, { q: question, a: option }]);
        setQuestion(null);
        setCurrentNode(null);
        setHistory((prev) => [...prev, { result: next }]);
      } else {
        // 다음 질문으로 이동
        const nextQuestion = Object.keys(next)[0];
        setCurrentNode(next);
        setQuestion(nextQuestion);
        setHistory((prev) => [...prev, { q: question, a: option }]);
      }
      setLoading(false);
    }, 300);
  };

  const handleReset = () => {
    setLoading(true);

    // 리셋 애니메이션을 위한 타임아웃
    setTimeout(() => {
      setCurrentNode(tree);
      setQuestion("어떤 장소가 좋나요?");
      setHistory([]);
      setLoading(false);
    }, 300);
  };

  useEffect(() => {
    const category = "반려견놀이터"; // 또는 상태값에서 받아와도 돼
    const number = 1; // 현재 선택된 number 값

    const url = `/api/localInfo?category=${encodeURIComponent(
      category
    )}&number=${number}&page=${currentPage}`;

    fetch(url)
      .then((res) => {
        if (!res.ok) {
          throw new Error("서버 응답 오류");
        }
        return res.json();
      })
      .then((data) => {
        setApiData(data);
      })
      .catch((err) => {
        console.error("데이터 불러오기 실패:", err.message);
      });
  }, [currentPage]); // 필요 시 category, number도 의존성에 추가

  // 이미지 로드 오류 처리 함수 추가
  const handleImageError = (e) => {
    e.target.src = "/images/default.jpg"; // 기본 이미지 대체
    e.target.alt = "이미지 준비중";
  };

  return (
    <div className="container">
      <h4 className="heading">반려동물과 어디갈지 고민될 때 추천받으세요</h4>
      <h1>오늘 어디로 놀러가지?</h1>

      {/* 이전 대화 히스토리 */}
      <div className="history-box">
        {history.map((entry, idx) =>
          entry.result ? (
            <div key={idx} className="result-box">
              <div className="result-heading">
                <span className="result-icon"></span>
                <div className="reco">추천 장소:</div>
                <h2>{entry.result}</h2>
              </div>

              {resultData[entry.result] && (
                <div className="result-details">
                  <div className="result-img-container">
                    <img
                      src={resultData[entry.result].img}
                      alt={entry.result}
                      className="result-img"
                      onError={handleImageError}
                    />
                  </div>
                  <p className="result-desc">
                    <h4>✔ {resultData[entry.result].desc}</h4>
                  </p>
                  <p className="result-info">
                    <h4>✔ {resultData[entry.result].info}</h4>
                  </p>

                  <div className="result-heading">
                    <span className="result-icon"></span>
                    <div className="reco">지역별 위치</div>
                    <h2>주변에서 찾기</h2>
                  </div>

                  {resultData[entry.result] && (
                    <div className="api-box">
                      {resultData[entry.result] && (
                        <div className="region-box">
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("전체")}
                          >
                            전체
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("경기도")}
                          >
                            경기도
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("서울특별시")}
                          >
                            서울특별시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("인천광역시")}
                          >
                            인천광역시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("강원도")}
                          >
                            강원도
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("대전광역시")}
                          >
                            대전광역시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("세종특별자치시")}
                          >
                            세종시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("충청도")}
                          >
                            충청도
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("광주광역시")}
                          >
                            광주광역시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("전라도")}
                          >
                            전라도
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("대구광역시")}
                          >
                            대구광역시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("울산광역시")}
                          >
                            울산광역시
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("부산광역시")}
                          >
                            부산광역시
                          </button>
                          <button
                              className="location-button"
                              onClick={() => handleRegionClick("경상도")}
                          >
                            경상도
                          </button>
                          <button
                            className="location-button"
                            onClick={() => handleRegionClick("제주특별자치도")}
                          >
                            제주도
                          </button>
                        </div>
                      )}
                    </div>
                  )}

                  {apiData &&
                    apiData.list &&
                    apiData.list.map((place, index) => (
                      <div key={index} className="place-card">
                        <h3>{place.name}</h3>
                        <p>
                          <strong>카테고리:</strong> {place.category}
                        </p>
                        <p>
                          <strong>주소:</strong> {place.address}
                        </p>
                        {place.url && (
                          <div className="btn-wrapper">
                            <a
                              href={place.url}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="link-button"
                            >
                              자세히 보기
                            </a>
                          </div>
                        )}
                        <p>
                          <strong>지역:</strong> {place.localName}
                        </p>
                      </div>
                    ))}
                  {apiData && apiData.totalPages && (
                    <div className="pagination">
                      <button
                        onClick={() => handlePageChange(currentPage - 1)}
                        disabled={currentPage === 0}
                      >
                        ← 이전
                      </button>
                      {Array.from(
                        { length: apiData.totalPages },
                        (_, index) => (
                          <button
                            key={index}
                            className={currentPage === index ? "active" : ""}
                            onClick={() => handlePageChange(index)}
                          >
                            {index + 1}
                          </button>
                        )
                      )}
                      <button
                        onClick={() => handlePageChange(currentPage + 1)}
                        disabled={currentPage === apiData.totalPages - 1}
                      >
                        다음 →
                      </button>
                    </div>
                  )}

                  {/* 리셋 버튼 */}
                  <div className="reset-button-container">
                    <button onClick={handleReset} className="reset-button">
                      다시 추천받고 싶어요
                    </button>
                  </div>
                </div>
              )}
            </div>
          ) : (
            <div key={idx} className="history-entry">
              <h2 className="history-question">Q: {entry.q}</h2>
              <p className="history-answer">👉 {entry.a}</p>
            </div>
          )
        )}
      </div>

      {/* 현재 질문 및 옵션 */}
      {question && (
        <div className={`current-question ${loading ? "loading" : ""}`}>
          <div className="question-box">
            <p className="question-text">Q: {question}</p>
          </div>

          <div className="option-buttons">
            {Object.keys(currentNode[question]).map((option) => (
              <button
                key={option}
                onClick={() => handleClick(option)}
                disabled={loading}
                className="option-button"
              >
                {option}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

export default ChatbotFlow;
