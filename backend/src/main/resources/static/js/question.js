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
            endpoint = `/api/questions/keyword?keyword=${encodeURIComponent(
                keyword
            )}&page=${page}&size=${pageSize}`;
        } else if (category !== "8") {
            endpoint = `/api/questions/category/${category}?&page=${page}`; //`${BASE_URL}/questions/category?category=${category}&page=${page}&size=${pageSize}`;
        } else {
            endpoint = `/api/questions?page=${page}&size=${pageSize}`;
        }
        // 콘솔 출력 추가
        console.log("📡 요청 URL:", endpoint);
        console.log("🔍 현재 검색어:", keyword);
        console.log("📂 현재 카테고리:", category);
        console.log("📄 현재 페이지:", page);

        fetch(endpoint)
            .then((response) => {
                if (!response.ok) {
                    throw new Error("서버 응답이 실패했습니다");
                }
                return response.json();
            })
            .then((data) => {
                console.log("✅ API 응답 데이터:", data);
                const questions = data.content || data.question || [];
                totalPages = data.totalPages || 1;
                currentPage = data.pageable?.pageNumber || page;
                renderQuestions(questions);
                renderPagination();
            })
            .catch((error) => {
                console.error("❌ 질문을 가져오는 중 오류 발생:", error);
            });
    }

    function renderQuestions(questions) {
        questionsContainer.innerHTML = "";

        questions.forEach((q, index) => {
            const qEl = document.createElement("div");
            qEl.classList.add("question");

            const answerList = q.answerList || [];
            const hasAnswer = answerList.length > 0;
            const answerContent = hasAnswer ? answerList[0].content : "답변 대기 중";
            const answerUser = hasAnswer ? answerList[0].userId : "없음";

            qEl.innerHTML = `
        <h3 class="question-title">Q. ${q.title}</h3>
        <p class="question-content">${q.content}</p>
        <span class="source"><img src="/img/profile.png" alt="plus" class="icon" />${answerUser}</span>
        <p class="answer-content">${answerContent}</p> 
      `;

            qEl.setAttribute("data-category", q.currentCategoryKey);
            qEl.addEventListener("click", () => {
                window.location.href = `/html/QA/answer.html?id=${q.questionKey}`;
            });

            questionsContainer.appendChild(qEl);

            // 콘솔로 질문 항목 확인
            console.log(`📝 질문 ${index + 1}:`, q);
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

            (function (pageNumber) {
                pageBtn.addEventListener("click", () =>
                    fetchAndRenderQuestions(
                        pageNumber,
                        currentSearchKeyword,
                        currentCategoryKey
                    )
                );
            })(i);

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

        // 콘솔로 페이지네이션 상태 확인
        console.log("📌 페이지네이션 렌더링 완료:", {
            currentPage,
            totalPages,
        });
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
