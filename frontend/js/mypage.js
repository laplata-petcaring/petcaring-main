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
        "https://23a14b5a-ec65-4d38-ba5e-63d426d1e563.mock.pstmn.io/api/mypage"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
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
      .then(([nameData, questionsData, answersData, petData]) => {
        rendernickname(nameData);
        renderQuestions(questionsData.question);
        renderAnswers(answersData);
        renderPet(petData);
      })
      .catch((error) => console.error("Error fetching data:", error));
  }

  //닉네임 목록 렌더링
  function rendernickname(user) {
    console.log(user);

    const nameList = document.getElementById("name-list");
    nameList.innerHTML = "";

    const li = document.createElement("li");
    li.innerHTML = `${user.nickname}`;
    nameList.appendChild(li);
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

  function renderPet(pets) {
    const petList = document.getElementById("pet-list");
    petList.innerHTML = "";

    pets.forEach((p) => {
      const li = document.createElement("li");

      // 질병 값 없으면 "없음"
      if (p.disease == "null") {
        p.disease = "없음";
      }

      // represent 값에 따라 라디오 checked
      const isChecked = p.represent ? "checked" : "";

      console.log(p);
      li.innerHTML = `
      <label class="custom-radio">
        <input type="radio" name="represent-pet" value="${p.petId}" ${isChecked}>
        <span class="checkmark"></span> 대표로 선택
      </label><br>
    
      

      <div class=th>
        <div class="pet-info">이름</div><div class="highlight">${p.petName}</strong></div>
      </div>

      <div class=th>
        <div class="pet-info">품종</div><div class="highlight">${p.breed}</strong></div>
      </div>

      <div class=th>
        <div class="pet-info">나이</div><div class="highlight">${p.age}살</strong></div>
      </div>

      <div class=th>
        <div class="pet-info">질병</div><div class="highlight">${p.disease}</strong></div>
      </div>

      <div class=th>
        <div class="pet-info">무게</div><div class="highlight">${p.weight}</strong></div>
      </div>

      
      
      <button class="edit-btn">수정</button>  
    

      `;
      // 수정 버튼 클릭 시 페이지 이동
      const editButton = li.querySelector(".edit-btn");
      editButton.onclick = () => {
        // 페이지 이동
        window.location.href = `editmypage.html?id=${p.petId}`;
      };
      petList.appendChild(li);
    });

    // 대표 선택 시 represent 업데이트 + 서버로 PUT 전송 (단일 펫)
    document
      .querySelectorAll('input[name="represent-pet"]')
      .forEach((radio) => {
        radio.addEventListener("change", (e) => {
          const selectedPetId = parseInt(e.target.value, 10);

          // 기존 대표 펫 찾기 (represent가 true인 펫)
          const currentRepresentPet = pets.find((p) => p.represent === true);
          console.log("기존 펫:", currentRepresentPet);
          // 새로 선택된 펫 찾기
          const selectedPet = pets.find((p) => p.petId === selectedPetId);

          // 로컬 데이터 represent 갱신
          pets.forEach((p) => {
            p.represent = p.petId === selectedPetId;
          });

          console.log("대표 펫 갱신됨:", selectedPet);

          const updateRepresentOnServer = (petId, representValue) => {
            return fetch(
              `https://12bd2556-816f-4d01-b9dc-2eb337f4d255.mock.pstmn.io/api/pet/${petId}`,
              {
                method: "PUT",
                headers: {
                  "Content-Type": "application/json",
                },

                body: JSON.stringify({
                  represent: representValue,
                }),
              }
            ).then((res) => {
              if (!res.ok) {
                throw new Error("서버 응답 오류");
              }
              return res.json();
            });
          };

          const promises = [];

          // 새 대표 펫 represent true로 서버에 업데이트
          promises.push(updateRepresentOnServer(selectedPetId, true));

          Promise.all(promises)
            .then((results) => {
              console.log("서버 응답:", results);
              alert("대표 반려동물이 저장되었습니다!");
            })
            .catch((error) => {
              console.error("PUT 실패:", error);
              alert("저장 실패. 다시 시도해 주세요.");
            });
        });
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
