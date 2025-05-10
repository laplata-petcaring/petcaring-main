window.onload = function () {
  const BASE_URL = "https://12bd2556-816f-4d01-b9dc-2eb337f4d255.mock.pstmn.io"; // pet 서버

  // 추가 버튼 클릭 이벤트
  document.querySelector(".button").addEventListener("click", () => {
    const age = document.getElementById("ageInput").value;
    const disease = document.getElementById("diseaseInput").value;
    const petName = document.getElementById("petNameInput").value;
    const breed = document.getElementById("breedInput").value;
    const weight = document.getElementById("weightInput").value;

    if (!age || !disease || !petName || !breed || !weight) {
      alert("모든 항목을 입력해 주세요!");
      return;
    }

    fetch(`${BASE_URL}/api/pet`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        breed: breed,
        age: age,
        disease: disease,
        petName: petName,
        weight: weight,
        represent: true,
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
