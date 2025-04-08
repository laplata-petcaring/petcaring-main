document.addEventListener("DOMContentLoaded", function () {
  const BASE_URL =
    "https://0401b385-b0f4-4305-b446-68b112427948.mock.pstmn.io/api";
  const searchInput = document.querySelector("input[type='text']");
  const searchButton = document.querySelector(".search-btn");
  const questionsContainer = document.querySelector(".questions");
  const categoryItems = document.querySelectorAll(".categories li");

  let currentPage = 0;
  const pageSize = 5;
  let totalPages = 1;
  let currentSearchKeyword = "";
  let currentCategoryKey = "8"; // 전체 보기 기본값

  // 질문 가져오기
  function fetchAndRenderQuestions(page = 0, keyword = "", category = "8") {
    let endpoint = "";

    if (keyword) {
      endpoint = `${BASE_URL}/questions/keyword?keyword=${encodeURIComponent(
        keyword
      )}&page=${page}&size=${pageSize}`;
    } else if (category !== "8") {
      endpoint = `${BASE_URL}/questions/category?category=${category}&page=${page}&size=${pageSize}`;
    } else {
      endpoint = `${BASE_URL}/question?page=${page}&size=${pageSize}`;
    }

    fetch(endpoint)
      .then((response) => {
        if (!response.ok)
          throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
        return response.json();
      })
      .then((data) => {
        const questions = data.content || data.question || [];
        totalPages = data.totalPages || 1;
        currentPage = data.pageable?.pageNumber || page;
        renderQuestions(questions);
        renderPagination();
      })
      .catch((error) => {
        console.error("질문을 가져오는 중 오류 발생:", error);
        questionsContainer.innerHTML =
          "<p>질문을 불러오는 데 문제가 발생했습니다.</p>";
      });
  }

  function renderQuestions(questions) {
    questionsContainer.innerHTML = "";

    questions.forEach((q) => {
      const qEl = document.createElement("div");
      qEl.classList.add("question");

      const answerList = q.answerList || [];
      const hasAnswer = answerList.length > 0;
      const answerContent = hasAnswer ? answerList[0].content : "답변 대기 중";
      const answerUser = hasAnswer ? answerList[0].userId : "없음";

      qEl.innerHTML = `
        <h3 class="question-title">${q.title}</h3>
        <p class="question-content">${q.content}</p>
        <span class="source"><img src="/backend/src/main/resources/static/img/profile.png" alt="plus" class="icon" />${answerUser}</span>
        <p class="answer-content">${answerContent}</p> 
      `;

      qEl.setAttribute("data-category", q.categoryKey);
      qEl.addEventListener("click", () => {
        window.location.href = `/frontend/html/QA/answer.html?id=${q.questionKey}`;
      });

      questionsContainer.appendChild(qEl);
    });
  }

  function renderPagination() {
    const pagination = document.createElement("div");
    pagination.className = "pagination";

    const prevBtn = document.createElement("button");
    prevBtn.textContent = "이전";
    prevBtn.disabled = currentPage === 0;
    prevBtn.addEventListener("click", () =>
      fetchAndRenderQuestions(
        currentPage - 1,
        currentSearchKeyword,
        currentCategoryKey
      )
    );
    pagination.appendChild(prevBtn);

    for (let i = 0; i < totalPages; i++) {
      const pageBtn = document.createElement("button");
      pageBtn.textContent = i + 1;
      if (i === currentPage) pageBtn.classList.add("active");
      pageBtn.addEventListener("click", () =>
        fetchAndRenderQuestions(i, currentSearchKeyword, currentCategoryKey)
      );
      pagination.appendChild(pageBtn);
    }

    const nextBtn = document.createElement("button");
    nextBtn.textContent = "다음";
    nextBtn.disabled = currentPage >= totalPages - 1;
    nextBtn.addEventListener("click", () =>
      fetchAndRenderQuestions(
        currentPage + 1,
        currentSearchKeyword,
        currentCategoryKey
      )
    );
    pagination.appendChild(nextBtn);

    const oldPagination = document.querySelector(".pagination");
    if (oldPagination) oldPagination.remove();
    questionsContainer.appendChild(pagination);
  }

  function fetchSearchResults() {
    const query = searchInput.value.trim();
    currentSearchKeyword = query;
    currentCategoryKey = "8"; // 검색 시 카테고리 필터 초기화
    fetchAndRenderQuestions(0, query, currentCategoryKey);
  }

  function filterByCategory(event) {
    const selectedCategory = event.target.dataset.category;
    currentCategoryKey = selectedCategory;
    currentSearchKeyword = ""; // 카테고리 선택 시 검색어 초기화
    searchInput.value = "";
    fetchAndRenderQuestions(0, "", currentCategoryKey);
  }

  categoryItems.forEach((item) => {
    item.addEventListener("click", filterByCategory);
  });

  searchButton.addEventListener("click", fetchSearchResults);
  searchInput.addEventListener("keyup", (e) => {
    if (e.key === "Enter") fetchSearchResults();
  });

  fetchAndRenderQuestions();
});
