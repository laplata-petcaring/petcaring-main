document.addEventListener("DOMContentLoaded", function () {
    const API_URL =
        "/api/questions";
    const searchInput = document.querySelector("input[type='text']");
    const searchButton = document.querySelector(".search-btn");
    const questionsContainer = document.querySelector(".questions");
    const categoryItems = document.querySelectorAll(".categories li");

    let allQuestions = [];
    let currentPage = 1;
    const pageSize = 5;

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
                allQuestions = data.question || [];
                renderPaginatedQuestions(allQuestions, 1);
            })
            .catch((error) => {
                console.error("질문을 가져오는 중 오류 발생:", error);
                questionsContainer.innerHTML =
                    "<p>질문을 불러오는 데 문제가 발생했습니다.</p>";
            });
    }

    // 질문 렌더링 (페이지 단위)
    function renderPaginatedQuestions(questions, page) {
        currentPage = page;
        questionsContainer.innerHTML = ""; // 초기화

        const start = (page - 1) * pageSize;
        const paginated = questions.slice(start, start + pageSize);

        paginated.forEach((q) => {
            const qEl = document.createElement("div");
            qEl.classList.add("question");

            const answerList = q.answerList || [];
            const hasAnswer = answerList.length > 0;
            const answerContent = hasAnswer ? answerList[0].content : "답변 대기 중";
            const answerUser = hasAnswer ? answerList[0].userId : "없음";

            qEl.innerHTML = `
        <h3 class="question-title">${q.title}</h3>
        <p class="question-content">${q.content}</p>
        <span class="source"><img src="/img/profile.png" alt="plus" class="icon" />${answerUser}</span>

        <p class="answer-content">${answerContent}</p> 
        `;

            qEl.setAttribute("data-category", q.categoryKey);
            qEl.addEventListener("click", () => {
                window.location.href = `/html/QA/answer.html?id=${q.questionKey}`;
            });

            questionsContainer.appendChild(qEl);
        });

        renderPagination(questions.length);
    }

    // 페이지네이션 렌더링
    function renderPagination(totalItems) {
        const totalPages = Math.ceil(totalItems / pageSize);
        const pagination = document.createElement("div");
        pagination.className = "pagination";

        const prevBtn = document.createElement("button");
        prevBtn.textContent = "이전";
        prevBtn.disabled = currentPage === 1;
        prevBtn.addEventListener("click", () =>
            renderPaginatedQuestions(allQuestions, currentPage - 1)
        );

        const nextBtn = document.createElement("button");
        nextBtn.textContent = "다음";
        nextBtn.disabled = currentPage === totalPages;
        nextBtn.addEventListener("click", () =>
            renderPaginatedQuestions(allQuestions, currentPage + 1)
        );

        pagination.appendChild(prevBtn);

        for (let i = 1; i <= totalPages; i++) {
            const pageBtn = document.createElement("button");
            pageBtn.textContent = i;
            if (i === currentPage) pageBtn.classList.add("active");
            pageBtn.addEventListener("click", () =>
                renderPaginatedQuestions(allQuestions, i)
            );
            pagination.appendChild(pageBtn);
        }

        pagination.appendChild(nextBtn);

        // 기존 pagination 제거 후 다시 추가
        const oldPagination = document.querySelector(".pagination");
        if (oldPagination) oldPagination.remove();

        questionsContainer.appendChild(pagination); // 중앙 하단 위치
    }

    // 검색 기능 (서버에서 검색 결과 가져오기)
    function fetchSearchResults() {
        const query = searchInput.value.trim();
        if (query === "") return fetchQuestions();


        const SEARCH_API = `/api/questions/keyword?keyword=${encodeURIComponent(
            query
        )}`;

        fetch(SEARCH_API)
            .then((response) => {
                if (!response.ok)
                    throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
                return response.json();
            })
            .then((data) => {
                allQuestions = data.content || [];
                renderPaginatedQuestions(allQuestions, 1);
            })
            .catch((error) => {
                console.error("검색 중 오류 발생:", error);
                questionsContainer.innerHTML =
                    "<p>검색 결과를 불러오는 데 문제가 발생했습니다.</p>";
            });
    }

    // 카테고리 필터링
    function filterByCategory(event) {
        const selectedCategory = event.target.dataset.category;
        document.querySelectorAll(".question").forEach((question) => {
            const questionCategory = question.getAttribute("data-category");
            if (selectedCategory === "8" || questionCategory === selectedCategory) {
                question.style.display = "block";
            } else {
                question.style.display = "none";
            }
        });

    }

    // 이벤트 등록
    categoryItems.forEach((item) => {
        item.addEventListener("click", filterByCategory);
    });

    searchButton.addEventListener("click", fetchSearchResults);
    searchInput.addEventListener("keyup", (e) => {
        if (e.key === "Enter") fetchSearchResults();
    });

    // 초기 로딩
    fetchQuestions();
});
