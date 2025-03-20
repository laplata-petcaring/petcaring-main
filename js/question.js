document.addEventListener("DOMContentLoaded", function () {
  const API_URL =
    "https://0401b385-b0f4-4305-b446-68b112427948.mock.pstmn.io/api/question"; // API 엔드포인트
  const searchInput = document.querySelector("input[type='text']");
  const searchButton = document.querySelector(".search-btn");
  const questionsContainer = document.querySelector(".questions");
  const categoryItems = document.querySelectorAll(".categories li");

  // 질문 목록 불러오기
  function fetchQuestions() {
    fetch(API_URL)
      .then((response) => {
        if (!response.ok) {
          throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
        }
        return response.json();
      })
      .then((data) => {
        console.log("받아온 질문 데이터:", data);
        displayQuestions(data.question); // 받아온 데이터를 렌더링
      })
      .catch((error) => {
        console.error("질문을 가져오는 중 오류 발생:", error);
        questionsContainer.innerHTML =
          "<p>질문을 불러오는 데 문제가 발생했습니다.</p>";
      });
  }

  // 질문 목록 렌더링
  function displayQuestions(questions) {
    questionsContainer.innerHTML = "";

    questions.forEach((question) => {
      const questionElement = document.createElement("div");
      questionElement.classList.add("question");

      // 답변이 있는 경우 첫 번째 답변을 출력하고, 없으면 "답변 대기 중" 표시
      const answerContent = question.answerList[0]?.content || "답변 대기 중";

      questionElement.innerHTML = `
        <h3>${question.title}</h3>
        <p>${question.content}</p>
        <span class="source">작성자: ${question.name}</span>
        <p>답변: ${answerContent}</p>
        <span class="source">답변자: ${
          question.answerList[0]?.userId || "없음"
        }</span>
      `;

      questionElement.setAttribute("data-category", question.categoryKey);

      // 게시글 클릭 시 answer.html?id=게시글ID로 이동
      questionElement.addEventListener("click", () => {
        window.location.href = `/answer.html?id=${question.questionKey}`;
      });

      questionsContainer.appendChild(questionElement);
    });
  }

  // 검색 기능 (제목, 내용, 답변까지 검색)
  function filterQuestions() {
    const query = searchInput.value.toLowerCase();
    document.querySelectorAll(".question").forEach((question) => {
      const title = question.querySelector("h3").textContent.toLowerCase();
      const content = question.querySelector("p").textContent.toLowerCase();
      const answer = question
        .querySelectorAll("p")[1]
        .textContent.toLowerCase();
      question.style.display =
        title.includes(query) ||
        content.includes(query) ||
        answer.includes(query)
          ? "block"
          : "none";
    });
  }

  // 카테고리별 필터링
  function filterByCategory(event) {
    const category = event.target.dataset.category;
    document.querySelectorAll(".question").forEach((question) => {
      question.style.display =
        question.getAttribute("data-category") === category ||
        category === "all"
          ? "block"
          : "none";
    });
  }

  //이벤트 리스너 등록
  searchButton.addEventListener("click", filterQuestions);
  searchInput.addEventListener("keyup", function (event) {
    if (event.key === "Enter") {
      filterQuestions();
    }
  });
  categoryItems.forEach((item) => {
    item.addEventListener("click", filterByCategory);
  });

  // 질문 목록 초기 렌더링 (API 호출)
  fetchQuestions();
});
