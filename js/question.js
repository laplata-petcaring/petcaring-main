document.addEventListener("DOMContentLoaded", function () {
  const searchInput = document.querySelector("input[type='text']");
  const searchButton = document.querySelector(".search-btn");
  const questionsContainer = document.querySelector(".questions");
  const categoryItems = document.querySelectorAll(".categories li");

  const dummyQuestions = [
    {
      question: [
        {
          questionKey: 27,
          categoryKey: 1,
          title: "강아지가 물어요",
          content: "어떻게 훈련시켜야 할까요?",
          name: "asdf",
          date: "2025-03-04T11:29:37",
          modifiedAt: "2025-03-14T21:30:16",
          answerList: [
            {
              answerKey: 20,
              content: "그러게요..",
              userId: "asdf",
              question: 27,
              date: "2025-03-13T16:12:04",
            },
          ],
        },
        {
          questionKey: 32,
          categoryKey: 1,
          title: "강아지가 물어요",
          content: "어떻게 훈련시켜야 할까요?",
          name: "asdf",
          date: "2025-03-05T16:54:20",
          modifiedAt: "2025-03-05T16:54:20",
          answerList: [
            {
              answerKey: null,
              content: null,
              userId: null,
              question: null,
              date: null,
            },
          ],
        },
        // 다른 질문들...
      ],
    },
  ];

  // 질문 목록 렌더링
  function displayQuestions() {
    questionsContainer.innerHTML = "";

    // dummyQuestions 배열에서 각 질문을 순차적으로 출력
    dummyQuestions.forEach((category) => {
      category.question.forEach((question) => {
        const questionElement = document.createElement("div");
        questionElement.classList.add("question");

        // 답변이 있는 경우 첫 번째 답변을 출력하고, 없으면 "답변 대기 중" 표시
        const answerContent = question.answerList[0].content
          ? question.answerList[0].content
          : "답변 대기 중";

        questionElement.innerHTML = `
          <h3>${question.title}</h3>
          <p>${question.content}</p>
          <span class="source">작성자: ${question.name}</span>
          <p>답변: ${answerContent}</p>
          <span class="source">답변자: ${
            question.answerList[0].userId || "없음"
          }</span>
        `;

        questionElement.setAttribute("data-category", question.categoryKey);

        // 게시글 클릭 시 answer.html?id=게시글ID로 이동
        questionElement.addEventListener("click", () => {
          window.location.href = `/answer.html?id=${question.questionKey}`;
        });

        questionsContainer.appendChild(questionElement);
      });
    });
  }

  // 검색 기능 개선 (제목, 내용, 답변까지 검색)
  function filterQuestions() {
    const query = searchInput.value.toLowerCase();
    document.querySelectorAll(".question").forEach((question) => {
      const title = question.querySelector("h3").textContent.toLowerCase();
      const content = question.querySelector("p").textContent.toLowerCase();
      const answer = question
        .querySelectorAll("p")[1]
        .textContent.toLowerCase(); // 답변도 포함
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
    const category = event.target.textContent;
    document.querySelectorAll(".question").forEach((question) => {
      question.style.display =
        question.getAttribute("data-category") === category ||
        category === "전체"
          ? "block"
          : "none";
    });
  }

  // 이벤트 리스너 등록
  searchButton.addEventListener("click", filterQuestions);
  searchInput.addEventListener("keyup", function (event) {
    if (event.key === "Enter") {
      filterQuestions();
    }
  });
  categoryItems.forEach((item) => {
    item.addEventListener("click", filterByCategory);
  });

  // 질문 목록 초기 렌더링
  displayQuestions();
});
