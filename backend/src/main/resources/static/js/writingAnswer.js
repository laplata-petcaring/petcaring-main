document.addEventListener("DOMContentLoaded", () => {
  const API_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io";
  const urlParams = new URLSearchParams(window.location.search);
  const questionKey = urlParams.get("id");
  const questionContainer = document.querySelector(
    ".ws-container .input-container p"
  );
  const answerTextarea = document.querySelector(
    ".ws-container .input-container textarea"
  );
  const submitButton = document.querySelector(
    ".ws-container .button-container .button"
  );

  if (!questionKey) {
    alert("질문 ID가 없습니다.");
    return;
  }

  // 질문 정보 가져오기
  fetch(`/api/questions/${questionKey}`)
    .then((response) => response.json())
    .then((data) => {
      console.log("Fetched data:", data); // 디버깅 로그 추가

      if (data && data.question && data.question.length > 0) {
        const questionData = data.question[0]; // 첫 번째 질문 객체
        questionContainer.innerHTML = `<strong>${questionData.title}</strong><br><br>${questionData.content}`;
      } else {
        questionContainer.textContent = "질문을 불러오는 데 실패했습니다.";
      }
    })
    .catch((error) => {
      console.error("질문을 가져오는 중 오류 발생:", error);
      questionContainer.textContent = "질문을 불러오는 데 실패했습니다.";
    });

  // 답변 제출하기
  submitButton.addEventListener("click", () => {
    const answerContent = answerTextarea.value.trim();
    if (!answerContent) {
      alert("답변을 입력해주세요.");
      return;
    }

    const answerData = {
      questionKey: Number(questionKey),
      content: answerContent,
    };

    fetch(`/api/question/${questionKey}/answer`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(answerData),
    })
      .then((response) => response.json())
      .then((data) => {
        console.log("Fetched data:", data);
        alert("답변이 성공적으로 등록되었습니다.");
        window.location.href = `/html/QA/answer.html?id=${questionKey}`; // 답변 목록 페이지로 이동
      })
      .catch((error) => {
        console.log("Fetched data:", error);
        console.error("답변 등록 중 오류 발생:", error);
        alert("답변 등록에 실패했습니다.");
      });
  });
});
