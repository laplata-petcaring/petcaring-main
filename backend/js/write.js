document.addEventListener("DOMContentLoaded", () => {
  const categories = document.querySelectorAll(".category");
  const titleInput = document.querySelector("input");
  const contentInput = document.querySelector("textarea");
  const submitButton = document.querySelector(".button");

  let selectedCategoryId = ""; // 선택한 카테고리 ID 저장

  // 로그인 여부 확인 함수
  function isLoggedIn() {
    return localStorage.getItem("token") !== null; // 토큰이 있으면 로그인 상태
  }

  // 로그인되지 않은 경우, 작성 페이지 접근 차단
  if (!isLoggedIn()) {
    alert("로그인이 필요합니다!");
    window.location.href = "/login.html"; // 로그인 페이지로 이동
    return;
  }

  // 로그인된 사용자 정보 가져오기
  const user = localStorage.getItem("username") || "익명 사용자"; // 실제 로그인 로직과 연동 필요

  // 카테고리 선택 시 활성화 효과
  categories.forEach((category) => {
    category.addEventListener("click", () => {
      categories.forEach((c) => c.classList.remove("active"));
      category.classList.add("active");
      selectedCategoryId = category.getAttribute("data-id");
    });
  });

  // 질문 등록 버튼 클릭 이벤트
  submitButton.addEventListener("click", async () => {
    const title = titleInput.value.trim();
    const content = contentInput.value.trim();

    if (!selectedCategoryId) {
      alert("카테고리를 선택해주세요.");
      return;
    }
    if (!title || !content) {
      alert("제목과 내용을 입력해주세요.");
      return;
    }

    const postData = {
      user: user, // 로그인된 사용자 정보 사용
      category: selectedCategoryId,
      title: title,
      content: content,
    };

    try {
      const token = localStorage.getItem("token"); // 로그인 토큰 가져오기

      const response = await fetch("https://your-api-endpoint.com/posts", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`, // 로그인 토큰 추가 (백엔드에서 인증)
        },
        body: JSON.stringify(postData),
      });

      if (!response.ok) {
        throw new Error("서버 오류 발생");
      }

      alert("질문이 성공적으로 등록되었습니다!");
      titleInput.value = "";
      contentInput.value = "";
      categories.forEach((c) => c.classList.remove("active"));
      selectedCategoryId = "";

      // 질문이 등록되면 게시글 목록(question.html)에도 즉시 반영
      if (window.opener) {
        const newPost = await response.json();
        window.opener.addPostToList(newPost);
      }

      window.location.href = "question.html"; // 게시글 목록으로 이동
    } catch (error) {
      alert("데이터 전송 중 오류 발생: " + error.message);
    }
  });
});
