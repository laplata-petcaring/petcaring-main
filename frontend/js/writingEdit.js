window.onload = function () {
  const BASE_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io";
  const urlParams = new URLSearchParams(window.location.search);
  const questionId = urlParams.get("id");
  let selectedCategoryId = null;

  if (questionId) {
    fetch(`${BASE_URL}/api/questions/${questionId}`)
      .then((res) => {
        if (!res.ok) throw new Error("서버 응답 오류");
        return res.json();
      })
      .then((data) => {
        const question = Array.isArray(data.question)
          ? data.question[0]
          : data.question || data;

        document.getElementById("titleInput").value = question.title || "";
        document.getElementById("contentTextarea").value =
          question.content || "";

        const categoryElements = document.querySelectorAll(".category");
        categoryElements.forEach((el) => {
          if (
            question.categoryKey &&
            el.dataset.id === String(question.categoryKey)
          ) {
            el.classList.add("selected");
            selectedCategoryId = el.dataset.id;
          }
        });
      })
      .catch((err) => {
        console.error("❌ 질문 불러오기 실패:", err);
        alert("질문 정보를 불러오는 데 문제가 발생했어요.");
      });
  }

  // 카테고리 선택
  const categoryElements = document.querySelectorAll(".category");
  categoryElements.forEach((el) => {
    el.addEventListener("click", () => {
      categoryElements.forEach((c) => c.classList.remove("selected"));
      el.classList.add("selected");
      selectedCategoryId = el.dataset.id;
    });
  });

  // 수정 버튼 클릭 이벤트
  document.querySelector(".button").addEventListener("click", () => {
    const updatedTitle = document.getElementById("titleInput").value;
    const updatedContent = document.getElementById("contentTextarea").value;

    if (!updatedTitle || !updatedContent || !selectedCategoryId) {
      alert("모든 항목을 입력해 주세요!");
      return;
    }

    fetch(`${BASE_URL}/api/questions/${questionId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        title: updatedTitle,
        content: updatedContent,
        categoryKey: selectedCategoryId,
      }),
    })
      .then((res) => {
        if (!res.ok) throw new Error("수정 실패");
        alert("질문이 수정되었어요!");
        window.location.href = `/frontend/html/QA/question.html`;
      })
      .catch((err) => {
        console.error("❌ 수정 중 에러:", err);
        alert("질문 수정에 실패했어요. 다시 시도해 주세요.");
      });
  });
};
