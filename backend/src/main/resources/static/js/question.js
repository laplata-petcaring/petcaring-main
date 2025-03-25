document.addEventListener("DOMContentLoaded", function () {
    const API_URL =
        "https://0401b385-b0f4-4305-b446-68b112427948.mock.pstmn.io/api/question";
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
                displayQuestions(data.question);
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

            const answerList = question.answers || [];
            const hasAnswer = answerList.length > 0;
            const answerContent = hasAnswer ? answerList[0].content : "답변 대기 중";
            const answerUser = hasAnswer ? answerList[0].userId : "없음";

            questionElement.innerHTML = `
        <h3>${question.title}</h3>
        <p>${question.content}</p>
        <span class="source">작성자: ${question.name || "익명"}</span>
        <p>답변: ${answerContent}</p>
        <span class="source">답변자: ${answerUser}</span>
      `;

            questionElement.setAttribute("data-category", question.categoryKey);

            questionElement.addEventListener("click", () => {
                window.location.href = `/frontend/html/QA/answer.html?id=${question.questionKey}`; //html경로 중요함
            });

            questionsContainer.appendChild(questionElement);
        });
    }

    // 검색 기능 (서버에서 검색 결과 가져오기)
    function fetchSearchResults() {
        const query = searchInput.value.trim();
        if (query === "") {
            fetchQuestions();
            return;
        }

        const SEARCH_API_URL = `https://0401b385-b0f4-4305-b446-68b112427948.mock.pstmn.io/api/questions/keyword?keyword=${encodeURIComponent(
            query
        )}`;

        fetch(SEARCH_API_URL)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
                }
                return response.json();
            })
            .then((data) => {
                console.log("검색 결과 JSON 데이터:", data);
                displayQuestions(data.content || []);
            })
            .catch((error) => {
                console.error("검색 중 오류 발생:", error);
                questionsContainer.innerHTML =
                    "<p>검색 결과를 불러오는 데 문제가 발생했습니다.</p>";
            });
    }

    // 카테고리별 필터링
    function filterByCategory(event) {
        const selectedCategory = event.target.dataset.category;
        document.querySelectorAll(".question").forEach((question) => {
            const questionCategory = question.getAttribute("data-category");
            if (selectedCategory === "all" || questionCategory === selectedCategory) {
                question.style.display = "block";
            } else {
                question.style.display = "none";
            }
        });
    }

    // 이벤트 리스너 등록
    categoryItems.forEach((item) => {
        item.addEventListener("click", filterByCategory);
    });

    searchButton.addEventListener("click", fetchSearchResults);
    searchInput.addEventListener("keyup", function (event) {
        if (event.key === "Enter") {
            fetchSearchResults();
        }
    });

    // 초기 질문 목록 로드
    fetchQuestions();
});
