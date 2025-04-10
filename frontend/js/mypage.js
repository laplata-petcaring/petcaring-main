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
    const accessToken = localStorage.getItem("access_token"); // 저장된 토큰 가져오기

    if (!accessToken) {
      alert("로그인 상태가 아닙니다.");
      return;
    }

    fetch("/api/auth/logout", {
      method: "POST",
      credentials: "include", // 쿠키 인증을 사용할 경우 포함
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${accessToken}`, // 토큰 포함
      },
    })
      .then((response) => {
        if (response.ok) {
          return response.json();
        } else {
          return response.json().then((data) => {
            throw new Error(data.message || "로그아웃 실패");
          });
        }
      })
      .then((data) => {
        if (data.message === "Logged out successfully") {
          alert("로그아웃 되었습니다.");
          localStorage.removeItem("access_token"); // 토큰 삭제
          window.location.href = "/frontend/html/main/main.html"; // 메인 페이지로 이동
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
        "https://23a14b5a-ec65-4d38-ba5e-63d426d1e563.mock.pstmn.io/api/questions/my"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
      fetch(
        "https://23a14b5a-ec65-4d38-ba5e-63d426d1e563.mock.pstmn.io/api/answer/my"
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
        window.location.href = `/frontend/html/QA/answer.html?id=${q.questionKey}`;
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
        window.location.href = `/frontend/html/QA/answer.html?id=${a.question}`;
      });
      answerList.appendChild(li);
    });
  }

  fetchData();
});
