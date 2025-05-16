document.addEventListener("DOMContentLoaded", () => {
    const userInput = document.getElementById("userInput");
    const chatBox = document.getElementById("chatBox");
    const sendButton = document.getElementById("sendButton");

    sendButton.addEventListener("click", sendMessage);
    userInput.addEventListener("keypress", (event) => {
        if (event.key === "Enter") {
            sendMessage();
        }
    });

    async function sendMessage() {
        const messageText = userInput.value.trim();
        if (messageText === "") return;

        userInput.value = "";
        appendMessage(messageText, "user-message");

        try {
            const GET_URL = `/api/pet`;
            const POST_URL = `/api/chat`; // POST는 이걸로 예시

            // GET으로 petId 가져오기
            const petResponse = await fetch(GET_URL);
            const petData = await petResponse.json();

            let petId = null;

            if (petData && Array.isArray(petData)) {
                const representPet = petData.find(pet => pet.represent === true);
                if (representPet) {
                    petId = representPet.petId;
                } else {
                    console.warn("represent 값이 true인 반려동물이 없습니다.");
                    if (petData.length > 0) {
                        petId = petData[0].petId;
                    } else {
                        console.error("반려동물 데이터가 없습니다.");
                    }
                }
            } else {
                console.error("유효하지 않은 반려동물 데이터 형식입니다.");
            }
            console.log("대표 반려동물 ID:", petId);

            // question + petId 같이 보내기
            const requestData = {
                question: messageText,
                petId: petId,
            };

            // POST 요청은 POST_URL로 보내야 함!
            const response = await fetch(POST_URL, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(requestData),
            });

            if (!response.ok) throw new Error(`서버 오류: ${response.status}`);

            const data = await response.json();

            if (data.response && data.buttons) {
                console.log(data);
                let responseText = data.response || "서버에서 응답을 받지 못했습니다.";

                // buttons도 화면에 띄우기
                let nutrientsButtonsHTML = "";
                if (Array.isArray(data.buttons) && data.buttons.length > 0) {
                    data.buttons.forEach((button) => {
                        nutrientsButtonsHTML += `<button class="nutrients-btn" data-action="${button.action}">${button.label}</button> `;
                    });

                    // 버튼 내용 한번에 이어서 출력하기
                    simulateTypingEffect(
                        responseText,
                        "bot-message",
                        true,
                        nutrientsButtonsHTML,
                        () => {
                            // 영양제 버튼 클릭 이벤트 추가
                            const nutrientButtons =
                                document.querySelectorAll(".nutrients-btn");
                            nutrientButtons.forEach((button) => {
                                button.addEventListener("click", async () => {
                                    const action = button.getAttribute("data-action");
                                    console.log("선택한 action:", action);

                                    const POST_URL =
                                        "/api/chat/supplements"; // 실제 서버 주소로 바꿔야 함
                                    const requestData = {
                                        petId: petId,
                                        action: action }; // 서버에 보낼 데이터 예시

                                    try {
                                        const response = await fetch(POST_URL, {
                                            method: "POST",
                                            headers: { "Content-Type": "application/json" },
                                            body: JSON.stringify(requestData),
                                        });

                                        const result = await response.json();
                                        console.log("서버 응답:", result);

                                        // 서버 응답 처리 (예: 화면에 추가로 출력)
                                        await displaySupplements(result);
                                    } catch (error) {
                                        console.error("POST 요청 중 에러:", error);
                                    }
                                });
                            });

                            chatBox.scrollTop = chatBox.scrollHeight;
                        }
                    );
                }
            } else if (data.response) {
                console.log(data);
                appendMessage(data.response, "bot-message", true); // ← isHTML true로 설정!
            } else if (data.prompt) {
                //데이터에 프롬프트 있는 경우
                //console.log(data);
                if(data.nutrients){
                    appendMessage(data.prompt, "bot-message", true); // ← isHTML true로 설정!
                    let responseText =
                        data.geminiResponse || "로그인을 진행한 후 반려동물 정보를 등록해주세요.";

                    // nutrients 데이터 추가
                    let nutrientsButtonsHTML = "";
                    if (Array.isArray(data.nutrients) && data.nutrients.length > 0) {
                        responseText += "<br>🐱궁금한 영양 성분 정보를 클릭하세요.🐶";
                        data.nutrients.forEach((nutrient) => {
                            nutrientsButtonsHTML += `<button class="nutrients-btn" data-name="${nutrient.name}">${nutrient.name}</button>`;
                        });
                    }

                    // 텍스트 타이핑 → 끝나면 버튼 추가
                    simulateTypingEffect(
                        responseText,
                        "bot-message",
                        true,
                        nutrientsButtonsHTML,
                        () => {
                            // nutrients 버튼 클릭 이벤트 추가
                            const nutrientButtons = document.querySelectorAll(".nutrients-btn");
                            nutrientButtons.forEach((button) => {
                                button.addEventListener("click", async () => {
                                    const nutrientName = button.getAttribute("data-name");
                                    await fetchNutrientInfo(nutrientName);
                                });
                            });

                            chatBox.scrollTop = chatBox.scrollHeight;
                        }
                    );
                }else{
                    appendMessage(data.prompt, "bot-message", true); // ← isHTML true로 설정!
                    appendMessage(data.geminiResponse, "bot-message", true); // ← isHTML true로 설정!
                }

            }else if (data.geminiResponse) {
                // geminiResponse 응답 처리
                let responseText =
                    data.geminiResponse || "로그인을 진행한 후 반려동물 정보를 등록해주세요.";

            // nutrients 데이터 추가
            let nutrientsButtonsHTML = "";
            if (Array.isArray(data.nutrients) && data.nutrients.length > 0) {
                responseText += "<br>🐱궁금한 영양 성분 정보를 클릭하세요.🐶";
                data.nutrients.forEach((nutrient) => {
                    nutrientsButtonsHTML += `<button class="nutrients-btn" data-name="${nutrient.name}">${nutrient.name}</button>`;
                });
            }

            // 텍스트 타이핑 → 끝나면 버튼 추가
            simulateTypingEffect(
                responseText,
                "bot-message",
                true,
                nutrientsButtonsHTML,
                () => {
                    // nutrients 버튼 클릭 이벤트 추가
                    const nutrientButtons = document.querySelectorAll(".nutrients-btn");
                    nutrientButtons.forEach((button) => {
                        button.addEventListener("click", async () => {
                            const nutrientName = button.getAttribute("data-name");
                            await fetchNutrientInfo(nutrientName);
                        });
                    });

                    chatBox.scrollTop = chatBox.scrollHeight;
                }
            );
        } else if (data.supplements) {
            console.log(data.supplements);

            // 선언 먼저
            let supplementsInfo = "";

            supplementsInfo += "영양제 정보를 추천해드릴게요 :) <br>";

            if (Array.isArray(data.supplements) && data.supplements.length > 0) {
                const firstDisease = data.supplements[0].disease; // 첫 번째 disease

                if (firstDisease === "없음") {
                    //질병이 없음인 경우.
                    for (let i = 0; i < data.supplements.length; i++) {
                        const supplements = data.supplements[i];
                        supplementsInfo += `
            <br> <a href="${supplements.url}" target="_blank">
            <button class="nutrients-btn">${supplements.name}</button></a>
            <br>이 영양제는 건강에 관심이 많은 ${supplements.pet_type}가 먹으면 좋아요!
            <br> 이 영양제는 ${supplements.content}에 도움이 되요.<br>
          `;
                        }
                    } else {
                        for (let i = 0; i < data.supplements.length; i++) {
                            const supplements = data.supplements[i];
                            supplementsInfo += `
            <br> <a href="${supplements.url}" target="_blank">
            <button class="nutrients-btn">${supplements.name}</button></a>
            <br>이 영양제는 ${supplements.disease} 질병이 있는 ${supplements.pet_type}가 먹으면 좋아요!
            <br> 이 영양제는 ${supplements.content}에 도움이 되요.<br>
          `;
                        }
                    }
                }

                // supplementsInfo += data.response;

                console.log(data.response);

                simulateTypingEffect(supplementsInfo, "bot-message", true);
            } else {
                console.error("잘못된 응답 데이터 형식입니다.");
                appendMessage("서버에서 잘못된 응답을 받았습니다.", "bot-message");
            }

            chatBox.scrollTop = chatBox.scrollHeight;
        } catch (error) {
            console.error("에러 발생:", error);
            appendMessage(
                "서버 오류가 발생했습니다. 다시 시도해 주세요.",
                "bot-message"
            );
        }

        chatBox.scrollTop = chatBox.scrollHeight;
    }

    async function fetchNutrientInfo(nutrientName) {
        try {
            const GET_URL = `/api/pet`;

            const petResponse = await fetch(GET_URL);
            const petData = await petResponse.json();
            let petId = null;

            if (petData && Array.isArray(petData)) {
                const representPet = petData.find(pet => pet.represent === true);
                if (representPet) {
                    petId = representPet.petId;
                } else {
                    console.warn("represent 값이 true인 반려동물이 없습니다.");
                    if (petData.length > 0) {
                        petId = petData[0].petId;
                    } else {
                        console.error("반려동물 데이터가 없습니다.");
                    }
                }
            } else {
                console.error("유효하지 않은 반려동물 데이터 형식입니다.");
            }
            console.log("대표 반려동물 ID:", petId);

            const url = `/api/chat/search?petId=${petId}&keyword=${encodeURIComponent(
                nutrientName
            )}`;
            const response = await fetch(url);
            if (!response.ok) throw new Error(`서버 오류: ${response.status}`);

            const data = await response.json();
            console.log("서버 응답 데이터:", data);

            // 서버에서 받은 응답 데이터 처리
            let nutrientInfo = data.response || "정보를 받을 수 없습니다.";

            if (Array.isArray(data.nutrient) && data.nutrient.length > 0) {
                const nutrient = data.nutrient[0]; // 첫 번째 영양 성분 정보

                nutrientInfo += `
                  <br><br>🥣 ${nutrient.name} (${nutrient.content}당)
                  <br>- 칼로리: ${nutrient.kcal}kcal
                  <br>- 물: ${nutrient.water}g
                  <br>- 단백질: ${nutrient.protein}g
                  <br>- 지방: ${nutrient.fat}g
                  <br>- 탄수화물: ${nutrient.carbohydrate}g
                  <br>- 설탕: ${nutrient.sugar}g
                  <br>- 식이섬유: ${nutrient.dietary_fiber}g
                  <br>- 칼슘: ${nutrient.calcium}mg
                  <br>- 나트륨: ${nutrient.sodium}mg
                  <br>- 비타민: ${nutrient.vitamin}mg
                `;
            }

            simulateTypingEffect(nutrientInfo, "bot-message", true);
        } catch (error) {
            console.error("에러 발생:", error);
            appendMessage("정보를 불러오는 중에 오류가 발생했습니다.", "bot-message");
        }
    }

    //영양제
    async function displaySupplements(data) {
        console.log(data);

        try {
            // const url = `/api/chat/supplements`;
            // const response = await fetch(url);
            // if (!response.ok) throw new Error(`서버 오류: ${response.status}`);
            //
            // const data = await response.json();
            // console.log("서버 응답 데이터 영양제:", data);

            let nutrientInfo = "";

            nutrientInfo += "영양제 정보를 추천해드릴게요 :) <br>";

            if (Array.isArray(data.supplements) && data.supplements.length > 0) {
                const firstDisease = data.supplements[0].disease; // 첫 번째 disease

                if (firstDisease === "없음") {
                    //질병이 없음인 경우.
                    for (let i = 0; i < data.supplements.length; i++) {
                        const supplements = data.supplements[i];
                        nutrientInfo += `
            <br> <a href="${supplements.url}" target="_blank">
            <button class="nutrients-btn">${supplements.name}</button></a>
            <br>이 영양제는 건강에 관심이 많은 ${supplements.pet_type}가 먹으면 좋아요!
            <br> 이 영양제는 ${supplements.content}에 도움이 되요.<br>
          `;
                    }
                } else {
                    for (let i = 0; i < data.supplements.length; i++) {
                        const supplements = data.supplements[i];
                        nutrientInfo += `
            <br> <a href="${supplements.url}" target="_blank">
            <button class="nutrients-btn">${supplements.name}</button></a>
            <br>이 영양제는 ${supplements.disease} 질병이 있는 ${supplements.pet_type}가 먹으면 좋아요!
            <br> 이 영양제는 ${supplements.content}에 도움이 되요.<br>
          `;
                    }
                }
            }

            simulateTypingEffect(nutrientInfo, "bot-message", true);
        } catch (error) {
            console.error("에러 발생:", error);
            appendMessage("정보를 불러오는 중에 오류가 발생했습니다.", "bot-message");
        }
    }

    function appendMessage(text, className, isHTML = false) {
        const message = document.createElement("div");
        message.className = `message ${className}`;
        if (isHTML) {
            message.innerHTML = text;
        } else {
            message.textContent = text;
        }
        chatBox.appendChild(message);
        chatBox.scrollTop = chatBox.scrollHeight;
    }

    // 타이핑 효과 함수
    function simulateTypingEffect(
        text,
        className,
        isHTML = false,
        nutrientsButtonsHTML = "",
        callback
    ) {
        const message = document.createElement("div");
        message.className = `message ${className}`;
        chatBox.appendChild(message);

        const typingSpeed = 5; // 타이핑 속도

        // [1] isHTML true일 경우: HTML 전체 삽입 후 버튼 추가 (타이핑 없이)
        if (isHTML) {
            message.innerHTML = text; // HTML 그대로 넣기
            if (nutrientsButtonsHTML) {
                message.innerHTML += nutrientsButtonsHTML;
            }
            if (callback) callback();
            chatBox.scrollTop = chatBox.scrollHeight;
            return;
        }

        // [2] isHTML false일 경우: 텍스트 타이핑 효과 적용
        let index = 0;
        const tempDiv = document.createElement("div");
        tempDiv.innerHTML = text;
        const finalText = tempDiv.textContent || tempDiv.innerText || "";

        function type() {
            if (index < finalText.length) {
                const nextChar = finalText.charAt(index);
                message.innerHTML += nextChar === "\n" ? "<br>" : nextChar;
                index++;
                chatBox.scrollTop = chatBox.scrollHeight;
                setTimeout(type, typingSpeed);
            } else {
                if (nutrientsButtonsHTML) {
                    message.innerHTML += nutrientsButtonsHTML;
                }
                if (callback) callback(); // 타이핑이 끝난 후 콜백 실행
            }
        }

        type();
    }
});
