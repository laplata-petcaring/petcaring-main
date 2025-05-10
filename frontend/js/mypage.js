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
      fetch(
        "https://12bd2556-816f-4d01-b9dc-2eb337f4d255.mock.pstmn.io/api/pet"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
    ])
      .then(([questionsData, answersData, petData]) => {
        renderQuestions(questionsData.question);
        renderAnswers(answersData);
        renderPet(petData);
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

  //펫 목록 렌더링
  function renderPet(pets) {
    const petList = document.getElementById("pet-list");

    petList.innerHTML = "";

    pets.forEach((p) => {
      const li = document.createElement("li");

      if (p.disease == "null" || p.disease === "") {
        p.disease = "없음";
      }

      li.innerHTML = `
        이름: <strong>${p.petName} </strong><br>
        품종: <strong>${p.breed} </strong><br>
        나이: <strong>${p.age}살</strong> <br>
        질병: <strong>${p.disease}</strong><br>
        무게: <strong>${p.weight}</strong><br>
        <button class="edit-btn">수정</button>  
        <!--<button class="post-btn">반려동물 추가</button>-->
      `;

      // 수정 버튼 클릭 시 페이지 이동
      const editButton = li.querySelector(".edit-btn");
      editButton.onclick = () => {
        // 페이지 이동
        window.location.href = `editmypage.html?id=${p.petId}`;
      };

      petList.appendChild(li);
    });

    // "반려동물 추가" 버튼 생성
    const addButton = document.createElement("button");
    addButton.textContent = "반려동물 추가";
    addButton.classList.add("post-btn");

    // 클릭 시 페이지 이동 (예시)
    addButton.onclick = () => {
      window.location.href = "postmypage.html";
    };

    // plus 영역에 버튼 추가
    petList.appendChild(addButton);
  }

  fetchData();
});
