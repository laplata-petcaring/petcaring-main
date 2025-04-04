document.addEventListener("DOMContentLoaded", function () {
    const searchInput = document.querySelector("input[type='text']");
    const searchButton = document.querySelector(".search-btn");
    const questionsContainer = document.querySelector(".questions");
    const categoryItems = document.querySelectorAll(".categories li");
    let savedPosts = [];

    const dummyQuestions = [
        {
            title: "강아지가 좋아하는 음식은 무엇인가요?",
            content: "강아지가 좋아하는 음식에 대해 궁금합니다.",
            author: "user1",
            category: "음식",
            answer: "강아지는 사료를 좋아합니다",
            answer_author: "강아지 전문가",
        },
        {
            title: "고양이가 질병에 걸리지 않게 하는 방법",
            content: "고양이가 질병에 걸리지 않게 하는 방법에 대해 알고 싶습니다.",
            author: "user2",
            category: "질병",
            answer: "평소에 관리를 잘 해주셔야 합니다",
            answer_author: "고양이 전문가",
        },
        {
            title: "여행 중 강아지 돌보기",
            content: "여행 중에 강아지를 어떻게 돌봐야 할까요?",
            author: "user3",
            category: "여행",
            answer:
                "강아지가 스트레스를 받을 수 있기에 많은 이동은 삼가하는 것이 좋습니다.",
            answer_author: "강아지 전문가",
        },
    ];

    function displayQuestions() {
        questionsContainer.innerHTML = "";

        dummyQuestions.forEach((question) => {
            const questionElement = document.createElement("div");
            questionElement.classList.add("question");
            questionElement.innerHTML = `
                <h3>${question.title}</h3>
                <p>${question.content}</p>
                <span class="source">작성자: ${question.author}</span>
                <p>${question.answer}</p>
                <span class="source">답변자: ${question.answer_author}</span>
            `;
            questionElement.setAttribute("data-category", question.category);
            questionsContainer.appendChild(questionElement);

            if (savedPosts.length < 2) {
                savedPosts.push(question);
            }
        });
    }

    function filterQuestions() {
        const query = searchInput.value.toLowerCase();
        document.querySelectorAll(".question").forEach((question) => {
            const title = question.querySelector("h3").textContent.toLowerCase();
            const content = question.querySelector("p").textContent.toLowerCase();
            question.style.display =
                title.includes(query) || content.includes(query) ? "block" : "none";
        });
    }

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

    searchButton.addEventListener("click", filterQuestions);
    searchInput.addEventListener("keyup", function (event) {
        if (event.key === "Enter") {
            filterQuestions();
        }
    });

    categoryItems.forEach((item) => {
        item.addEventListener("click", filterByCategory);
    });

    displayQuestions();
    console.log(savedPosts);
});