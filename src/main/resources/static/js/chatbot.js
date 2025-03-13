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

        // 사용자 메시지 추가
        const userMessage = document.createElement("div");
        userMessage.className = "message user-message";
        userMessage.textContent = userInput.value;
        chatBox.appendChild(userMessage);

        // 입력 필드 초기화
        const messageText = userInput.value;
        userInput.value = "";

        try {
            // 서버 요청 (GET 방식)
            const url = `http://localhost:8080/api/chat/search?keyword=${encodeURIComponent(
                messageText
            )}`;
            console.log(`요청 URL: ${url}`); // 디버깅용

            const response = await fetch(url, { method: "GET" });

            if (!response.ok) throw new Error("서버 응답 오류");

            const data = await response.json();
            console.log("서버 응답 데이터:", data);

            // 챗봇 응답 추가
            const botMessage = document.createElement("div");
            botMessage.className = "message bot-message";
            botMessage.textContent =
                data.geminiresponse || "서버에서 응답을 받지 못했습니다.";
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
        chatBox.scrollTop = chatBox.scrollHeight;
    }
});