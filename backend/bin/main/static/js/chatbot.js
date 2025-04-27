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
        if (userInput.value.trim() === "") return;

        const messageText = userInput.value;
        userInput.value = "";

        // 사용자 메시지 화면에 추가
        const userMessage = document.createElement("div");
        userMessage.className = "message user-message";
        userMessage.textContent = messageText;
        chatBox.appendChild(userMessage);

        try {
            // `questionKey`를 URL 경로 안에 포함
            const url = `${window.location.origin}/api/chat/search/${encodeURIComponent(
                messageText
            )}`;
            console.log(`요청 URL: ${url}`); // 디버깅용

            const response = await fetch(
                `/api/chat/search?keyword=${encodeURIComponent(
                    messageText
                )}`
            );

            if (!response.ok) throw new Error("서버 응답 오류");

            const data = await response.json();
            console.log("서버 응답 데이터:", data);

            // 챗봇 응답 메시지 생성
            const botMessage = document.createElement("div");
            botMessage.className = "message bot-message";

            // geminiResponse 내용 가져오기
            let responseText =
                data.geminiResponse || "서버에서 응답을 받지 못했습니다.";

            // nutrients 데이터 추가 출력
            if (
                data.nutrients &&
                Array.isArray(data.nutrients) &&
                data.nutrients.length > 0
            ) {
                responseText += "\n\n🐱영양 성분 정보🐶";
                data.nutrients.forEach((nutrient) => {
                    responseText += `\n\n🥣 ${nutrient.name} (${nutrient.content}당)`;
                    responseText += `\n- 칼로리: ${nutrient.kcal}kcal`;
                    responseText += `\n- 단백질: ${nutrient.protein}g`;
                    responseText += `\n- 지방: ${nutrient.fat}g`;
                    responseText += `\n- 탄수화물: ${nutrient.carbohydrate}g`;
                    responseText += `\n- 식이섬유: ${nutrient.dietary_fiber}g`;
                    responseText +=
                        "\n\n영양성분표의 출처: 농촌진흥청 국립농업과학원의 데이터";
                });
            }

            // `<br>` 태그를 사용해 줄바꿈 처리!
            botMessage.innerHTML = responseText.replace(/\n/g, "<br>");
            chatBox.appendChild(botMessage);
        } catch (error) {
            console.error("Error fetching chat response:", error);
            const errorMessage = document.createElement("div");
            errorMessage.className = "message bot-message";
            errorMessage.textContent =
                "서버 오류가 발생했습니다. 다시 시도해 주세요.";
            chatBox.appendChild(errorMessage);
        }

        // 스크롤 아래로 이동
        //chatBox.scrollTop = chatBox.scrollHeight;
    }
});
