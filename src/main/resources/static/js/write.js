document.addEventListener("DOMContentLoaded", () => {
    const categories = document.querySelectorAll(".category");
    const titleInput = document.querySelector("input");
    const contentInput = document.querySelector("textarea");
    const submitButton = document.querySelector(".button");

    let selectedCategoryId = ""; // 선택한 카테고리 ID 저장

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
        const user = "testUser"; // 실제 로그인된 사용자 정보로 변경 필요

        if (!selectedCategoryId) {
            alert("카테고리를 선택해주세요.");
            return;
        }
        if (!title || !content) {
            alert("제목과 내용을 입력해주세요.");
            return;
        }

        const postData = {
            user: user,
            category: selectedCategoryId,
            title: title,
            content: content,
        };

        try {
            const response = await fetch("https://your-api-endpoint.com/posts", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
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
        } catch (error) {
            alert("데이터 전송 중 오류 발생: " + error.message);
        }
    });
});