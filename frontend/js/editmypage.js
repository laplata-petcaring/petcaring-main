window.onload = function () {
  const BASE_URL = "https://12bd2556-816f-4d01-b9dc-2eb337f4d255.mock.pstmn.io"; // 서버

  // POST할 땐 id 필요 없음 → 이 코드 블록 통째로 제거
  /*
  const urlParams = new URLSearchParams(window.location.search);
  const questionId = urlParams.get("id");
  */

  // 추가 버튼 클릭 이벤트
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

    fetch(`${BASE_URL}/api/pet`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        breed: updatedbreedInput,
        age: updatedage,
        disease: updateddisease,
        petName: updatedpetName,
        weight: updatedweight,
        userId: "asdf", // userId도 POST할 땐 필요 (임시로 넣었음)
      }),
    })
      .then((res) => {
        if (!res.ok) throw new Error("추가 실패");
        alert("반려동물 정보가 추가되었어요!");
        window.location.href = `/frontend/html/mypage/mypage.html`;
      })
      .catch((err) => {
        console.error("추가 중 에러:", err);
        alert("정보 추가에 실패했어요. 다시 시도해 주세요.");
      });
  });
};
