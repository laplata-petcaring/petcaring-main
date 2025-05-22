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
      }})
        .then((response) => {
          if (response.redirected) {
            // 서버가 리다이렉트 응답을 보낸 경우
            window.location.href = response.url;
          } else if (response.ok) {
            // 리다이렉트가 없지만 성공적인 경우 (fallback)
            alert("로그아웃 되었습니다.");
            window.location.href = "https://petcaring.site/main";
          } else {
            window.location.href = "https://petcaring.site/users/login";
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
      fetch(
          "/api/pet"
      ).then((response) => response.json()), // 실제 API 엔드포인트 사용
      fetch("/api/mypage").then((response) => response.json())
    ])
        .then(([questionsData, answersData, petData, mypageUserData]) => {
          rendernickname(mypageUserData);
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
        window.location.href = `/html/mypage/editmypage.html?id=${p.petId}`;
      };

      petList.appendChild(li);
    });


    // 대표 선택 시 represent 업데이트 + 서버로 PUT 전송 (단일 펫)
    document
        .querySelectorAll('input[name="represent-pet"]')
        .forEach((radio) => {
          radio.addEventListener("change", (e) => {
            const selectedPetId = parseInt(e.target.value, 10);

            // represent 값 갱신 (로컬 데이터 업데이트)
            pets.forEach((p) => {
              p.represent = p.petId === selectedPetId;
            });

            const selectedPet = pets.find((p) => p.petId === selectedPetId);

            console.log("대표 펫 갱신됨:", selectedPet);

            // 서버로 PUT 요청 (대표펫만 전송)
            fetch(
                `/api/pet/${selectedPetId}`,
                {
                  method: "PUT",
                  headers: {
                    "Content-Type": "application/json",
                  },
                  body: JSON.stringify({
                    age: selectedPet.age,
                    breed: selectedPet.breed,
                    disease: selectedPet.disease,
                    petName: selectedPet.petName,
                    weight: selectedPet.weight,
                    represent: selectedPet.represent,
                  }),
                }
            )
                .then((res) => {
                  if (!res.ok) {
                    throw new Error("서버 응답 오류");
                  }
                  return res.json();
                })
                .then((data) => {
                  console.log("서버 응답:", data);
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
      window.location.href = "/html/mypage/postmypage.html";
    };

    // plus 영역에 버튼 추가
    petList.appendChild(addButton);
  }

  fetchData();
});
