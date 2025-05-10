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

    // 메시지 전송 함수
    async function sendMessage() {
        const messageText = userInput.value.trim();
        if (messageText === "") return;

        // 사용자 입력 초기화
        userInput.value = "";

        // 사용자 메시지 추가
        appendMessage(messageText, "user-message");

        try {
            const GET_URL = `/api/pet`;
            const POST_URL = `/api/chat`; // POST는 이걸로 예시

// GET으로 petId 가져오기
            const petResponse = await fetch(GET_URL);
            const petData = await petResponse.json();
            const petId = petData[0].petId;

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

            let responseText =
                data.response || "서버에서 응답을 받지 못했습니다.";

            // nutrients 데이터 추가
            let nutrientsButtonsHTML = "";
            if (Array.isArray(data.nutrients) && data.nutrients.length > 0) {
                responseText += "<br><br>🐱궁금한 영양 성분 정보를 클릭하세요.🐶";
                data.nutrients.forEach((nutrient) => {
                    nutrientsButtonsHTML += `<br><button class="nutrients-btn" data-name="${nutrient.name}">${nutrient.name}</button>`;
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
            const url = `/api/chat/search?keyword=${encodeURIComponent(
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

        let index = 0;
        const typingSpeed = 5; // 타이핑 속도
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
                // 타이핑이 끝난 후 버튼을 동일한 박스에 추가
                if (nutrientsButtonsHTML) {
                    message.innerHTML += nutrientsButtonsHTML;
                }
                if (callback) callback(); // 타이핑이 끝난 후 콜백 실행
            }
        }

        type();
    }
});
