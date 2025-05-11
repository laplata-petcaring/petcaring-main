window.onload = function () {
  const BASE_URL = "https://12bd2556-816f-4d01-b9dc-2eb337f4d255.mock.pstmn.io"; //oet 서버버
  const urlParams = new URLSearchParams(window.location.search);
  const questionId = urlParams.get("id");

  if (questionId) {
    fetch(`${BASE_URL}/api/pet/${questionId}`)
      .then((res) => {
        if (!res.ok) throw new Error("서버 응답 오류");
        return res.json();
      })
      .then((data) => {
        const question = Array.isArray(data.question)
          ? data.question[0]
          : data.question || data;

        if (question.disease == "null" || question.disease == "") {
          question.disease = "없음";
        }
        document.getElementById("breedInput").value = question.breed || "";
        document.getElementById("ageInput").value = question.age || "";
        document.getElementById("diseaseInput").value = question.disease || "";
        document.getElementById("petNameInput").value = question.petName || "";
        document.getElementById("weightInput").value = question.weight || "";

        console.log(data);
      })
      .catch((err) => {
        console.error("질문 불러오기 실패:", err);
        alert("질문 정보를 불러오는 데 문제가 발생했어요.");
      });
  }

  // 수정 버튼 클릭 이벤트
  document.querySelector(".button").addEventListener("click", () => {
    const updatedage = document.getElementById("ageInput").value;
    const updateddisease = document.getElementById("diseaseInput").value;
    const updatedpetName = document.getElementById("petNameInput").value;
    const updatedbreedInput = document.getElementById("breedInput").value;
    const updatedweight = document.getElementById("weightInput").value;

    if (
      !updatedage ||
      !updateddisease ||
      !updatedpetName ||
      !updatedbreedInput ||
      !updatedweight
    ) {
      alert("모든 항목을 입력해 주세요!");
      return;
    }

    fetch(`${BASE_URL}/api/pet/${questionId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        breedInput: updatedbreedInput,
        age: updatedage,
        disease: updateddisease,
        petName: updatedpetName,
        weight: updatedweight,
      }),
    })
      .then((res) => {
        if (!res.ok) throw new Error("수정 실패");
        alert("정보가 수정되었어요!");
        window.location.href = `/frontend/html/mypage/mypage.html`;
      })
      .catch((err) => {
        console.error("수정 중 에러:", err);
        alert("정보 수정에 실패했어요. 다시 시도해 주세요.");
      });
  });
};
