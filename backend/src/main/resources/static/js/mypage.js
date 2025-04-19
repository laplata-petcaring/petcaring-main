document.addEventListener("DOMContentLoaded", function () {
  const tabButtons = document.querySelectorAll(".tab-button");
  const tabContents = document.querySelectorAll(".tab-content");
  const logoutButton = document.querySelector(".logout-btn");

  tabButtons.forEach((button) => {
    button.addEventListener("click", function () {
      tabButtons.forEach((btn) => btn.classList.remove("active"));
      tabContents.forEach((content) => content.classList.remove("active"));

      this.classList.add("active");
      document.getElementById(this.dataset.tab).classList.add("active");
    });
  });

  // 로그아웃 요청
  logoutButton.addEventListener("click", function () {
    fetch("/logout", {
      method: "POST", headers: {
        "Content-Type": "application/x-www-form-urlencoded",
        //"X-CSRF-TOKEN": getCsrfToken() // CSRF 토큰이 필요할 수 있음
      }})
        .then((response) => {
          if (response.redirected) {
            // 서버가 리다이렉트 응답을 보낸 경우
            window.location.href = response.url;
          } else if (response.ok) {
            // 리다이렉트가 없지만 성공적인 경우 (fallback)
            alert("로그아웃 되었습니다.");
            window.location.href = "/main";
          } else {
            throw new Error("로그아웃 실패");
          }
        })
        .catch((error) => {
          console.error("Logout error:", error);
          alert("로그아웃에 실패했습니다. 다시 시도해주세요.");
        });
  });

  // 질문 및 답변 목록 불러오기
  function fetchData() {
    Promise.all([
      fetch(
        "/api/question/my"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
      fetch(
        "/api/answer/my"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
    ])
      .then(([questionsData, answersData]) => {
        renderQuestions(questionsData.question);
        renderAnswers(answersData);
      })
      .catch((error) => console.error("Error fetching data:", error));
  }

  // 질문 목록 렌더링
  function renderQuestions(questions) {
    const questionList = document.getElementById("question-list");
    questionList.innerHTML = "";

    questions.forEach((q) => {
      const li = document.createElement("li");
      li.innerHTML = `<strong>${q.title}</strong> <br> ${q.content}`;
      li.addEventListener("click", () => {
        window.location.href = `/html/QA/answer.html?id=${q.questionKey}`;
      });
      questionList.appendChild(li);
    });
  }

  // 답변 목록 렌더링
  function renderAnswers(answers) {
    const answerList = document.getElementById("answer-list");
    answerList.innerHTML = "";

    answers.forEach((a) => {
      const li = document.createElement("li");
      li.textContent = `${a.content}`;
      li.addEventListener("click", () => {
        window.location.href = `/html/QA/answer.html?id=${a.question}`;
      });
      answerList.appendChild(li);
    });
  }

  fetchData();
});
