document.addEventListener("DOMContentLoaded", () => {
    const API_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io"; // 이 URL은 실제 백엔드 API URL로 변경해야 합니다.
    const postContainer = document.getElementById("my_posts-container");

    const urlParams = new URLSearchParams(window.location.search);
    const postId = urlParams.get("id");

    if (!postContainer) {
        console.error("오류: my_posts-container 요소를 찾을 수 없음!");
        return;
    }

    // "카테고리 hello" div 생성 및 추가
    const helloDiv = document.createElement("div");
    helloDiv.textContent = "카테고리";
    helloDiv.classList.add("hello-message");
    postContainer.appendChild(helloDiv);

    // --- 로그인 상태 및 사용자 정보를 페이지 로드 시 한 번만 가져옵니다. ---
    let authData = { authenticated: false, roles: [], username: null }; // 초기값 설정

    fetch("/api/auth/status")
        .then(response => response.json())
        .then(data => {
            authData = data; // 가져온 인증 데이터를 저장
            console.log("인증 상태 로드됨:", authData);
            // 인증 데이터 로드 후 게시글 데이터를 가져오고 렌더링합니다.
            fetchQuestionAndRender(postId, authData);
        })
        .catch(error => {
            console.error("인증 상태를 가져오는 중 오류:", error);
            // 오류 발생 시에도 게시글은 렌더링하되, 인증 관련 기능은 제한
            fetchQuestionAndRender(postId, authData);
        });
    // --- 로그인 상태 및 사용자 정보 로드 끝 ---


    function fetchQuestionAndRender(postId, authData) {
        fetch(`/api/questions/${postId}`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
                }
                return response.json();
            })
            .then((data) => {
                if (!data || !data.question || data.question.length === 0) {
                    postContainer.innerHTML = "해당 게시글을 찾을 수 없습니다.";
                    return;
                }

                const post = data.question[0]; // 게시글 정보

                // 카테고리 영역
                const categoryContainer = document.createElement("div");
                categoryContainer.classList.add("category-container");

                const category = document.createElement("p");
                category.classList.add("category");
                category.textContent =
                    ["질병", "치료", "의약품", "건강", "음식", "여행", "생활", "기타"][
                    post.categoryKey - 1
                        ] || "기타";
                categoryContainer.appendChild(category);

                // 게시글 영역
                const postDiv = document.createElement("div");
                postDiv.classList.add("post");

                const title = document.createElement("h1");
                title.textContent = post.title;

                const author = document.createElement("p");
                author.textContent = ` ${post.nickname}`; // 질문 작성자 닉네임 (표시용)
                author.classList.add("author");

                const createdAt = document.createElement("p");
                createdAt.textContent = ` ${new Date(post.date).toLocaleString()}`;
                createdAt.classList.add("created-at");

                const authorAndDateDiv = document.createElement("div");
                authorAndDateDiv.classList.add("author-and-date");
                authorAndDateDiv.appendChild(author);
                authorAndDateDiv.appendChild(createdAt);

                const content = document.createElement("h4");
                content.textContent = post.content;

                // 질문 관리 버튼 (수정/삭제) - 본인이 작성한 질문에만 보이도록
                const questionButtons = document.createElement("div");
                questionButtons.classList.add("question-buttons-container");

                // --- 질문 작성자 비교 로직: post.name 사용 ---
                if (authData.authenticated && authData.roles.includes("USER") && authData.username === post.name) { // post.name 필드 사용
                    const editQuestionButton = document.createElement("button");
                    editQuestionButton.textContent = "질문 수정";
                    editQuestionButton.onclick = () => {
                        window.location.href = `/html/QA/writingEdit.html?id=${post.questionKey}`;
                    };

                    const deleteQuestionButton = document.createElement("button");
                    deleteQuestionButton.textContent = "질문 삭제";
                    deleteQuestionButton.onclick = () => deleteQuestion(post.questionKey);

                    questionButtons.appendChild(editQuestionButton);
                    questionButtons.appendChild(deleteQuestionButton);
                }


                postDiv.appendChild(title);
                postDiv.appendChild(authorAndDateDiv);
                postDiv.appendChild(content);
                postDiv.appendChild(questionButtons); // 질문 수정/삭제 버튼 컨테이너

                // 지식 공유 & 답변 버튼 묶기
                const shareReplyContainer = document.createElement("div");
                shareReplyContainer.classList.add("share-reply-container");

                const shareKnowledge = document.createElement("div");
                shareKnowledge.textContent = "당신의 지식을 공유해주세요";
                shareKnowledge.classList.add("share-knowledge");

                const replyButton = document.createElement("button");
                replyButton.textContent = "나도 답변하기";
                replyButton.classList.add("reply-button");
                replyButton.id = "reply-button";

                replyButton.addEventListener("click", () => {
                    if (!authData.authenticated) {
                        alert("로그인이 필요합니다!");
                        window.location.href = "/users/login";
                    } else {
                        if (authData.roles.includes("ADMIN") || authData.roles.includes("USER")) {
                            if (postId) {
                                window.location.href = `writingAnswer.html?id=${postId}`;
                            } else {
                                alert("질문 ID를 찾을 수 없습니다.");
                            }
                        } else {
                            alert("권한이 없습니다.");
                        }
                    }
                });

                shareReplyContainer.appendChild(shareKnowledge);
                shareReplyContainer.appendChild(replyButton);

                // 댓글 영역 (답변 영역)
                const commentsContainer = document.createElement("div");
                commentsContainer.classList.add("comments-container");

                const commentsTitle = document.createElement("h2");
                commentsContainer.appendChild(commentsTitle);

                const commentsSection = document.createElement("div");
                commentsSection.classList.add("comments-section");


                if (post.answerList && post.answerList.length > 0) {
                    post.answerList.forEach((answer) => {
                        const commentDiv = document.createElement("div");
                        commentDiv.classList.add("comment");

                        const commenterSpan = document.createElement("span");
                        commenterSpan.classList.add("commenter");
                        commenterSpan.textContent = ` ${answer.nickname}`; // 답변 작성자 닉네임 (표시용)

                        const dateSpan = document.createElement("span");
                        dateSpan.classList.add("date");
                        dateSpan.textContent = `${new Date(answer.date).toLocaleString()}`;

                        const commentTextSpan = document.createElement("h3");
                        commentTextSpan.classList.add("comment-text");
                        commentTextSpan.textContent = answer.content;

                        const deleteAnswerButton = document.createElement("button");
                        deleteAnswerButton.textContent = "답변 삭제";
                        deleteAnswerButton.classList.add("delete-button");
                        deleteAnswerButton.style.display = 'none'; // 기본적으로 숨김

                        // --- 답변 작성자 비교 로직: answer.userId 사용 ---
                        // authData.username은 LoginCheckController에서 반환하는 로그인한 사용자의 username (ID)
                        // answer.userId는 백엔드에서 내려오는 답변 작성자의 userId (ID)
                        if (authData.authenticated && authData.roles.includes("USER") && authData.username === answer.userId) {
                            deleteAnswerButton.style.display = 'inline-block'; // 본인 답변이면 버튼 보이기
                            deleteAnswerButton.onclick = () => {
                                if (confirm("정말 이 답변을 삭제하시겠습니까?")) {
                                    deleteAnswer(post.questionKey, answer.answerKey);
                                }
                            };
                        }

                        commentDiv.appendChild(commenterSpan);
                        commentDiv.appendChild(dateSpan);
                        commentDiv.appendChild(commentTextSpan);
                        commentDiv.appendChild(deleteAnswerButton); // 버튼을 미리 추가해두고 display 속성으로 제어
                        commentsSection.appendChild(commentDiv);
                    });
                } else {
                    commentsSection.textContent = "답변이 없습니다.";
                }

                commentsContainer.appendChild(commentsSection);

                // 최종적으로 DOM에 요소 추가 순서
                postContainer.appendChild(categoryContainer);
                postContainer.appendChild(postDiv);
                postContainer.appendChild(shareReplyContainer);
                postContainer.appendChild(commentsContainer);
            })
            .catch((error) => {
                console.error("게시글 데이터를 가져오는 중 오류 발생:", error.message);
                postContainer.innerHTML = "게시글을 불러오는 데 문제가 발생했습니다.";
            });
    }

    // 질문 삭제 함수 (이전과 동일, 에러 처리 강화)
    function deleteQuestion(questionKey) {
        if (!confirm("정말 이 질문을 삭제하시겠습니까?")) return;

        fetch(`/api/question/${questionKey}`, {
            method: "DELETE",
            credentials: "include" // 세션 쿠키 등을 포함하여 요청
        })
            .then(response => {
                if (!response.ok) {
                    // 서버에서 403 Forbidden 응답이 올 경우, 직접 작성한 질문이 아니라는 메시지를 보여줄 수 있습니다.
                    if (response.status === 403) {
                        alert("질문 삭제 권한이 없습니다. (본인이 작성한 질문만 삭제 가능)");
                    } else {
                        throw new Error(`서버 오류! 상태 코드: ${response.status}`);
                    }
                }
                return response.json(); // 성공 응답의 JSON 본문 파싱 (예: { success: true })
            })
            .then(data => {
                if (data.success) { // 백엔드가 { success: true }와 같은 응답을 보낸다고 가정
                    alert("질문이 삭제되었습니다.");
                    window.location.href = "/html/QA/question.html"; // 질문 목록 페이지로 이동
                } else {
                    // 백엔드가 success: false와 같은 응답을 보낼 경우
                    alert("질문 삭제에 실패했습니다.");
                }
            })
            .catch(error => {
                console.error("질문 삭제 중 오류:", error.message);
                alert("질문 삭제에 실패했습니다: " + error.message);
            });
    }

    // 답변 삭제 함수 (이전과 동일, 에러 처리 강화)
    function deleteAnswer(questionKey, answerKey) {
        if (!confirm("정말 이 답변을 삭제하시겠습니까?")) return;

        fetch(`/api/question/${questionKey}/answer/${answerKey}`, {
            method: "DELETE",
            credentials: "include" // 세션 쿠키 등을 포함하여 요청
        })
            .then((response) => {
                if (!response.ok) {
                    // 서버에서 403 Forbidden 응답이 올 경우, 직접 작성한 답변이 아니라는 메시지를 보여줄 수 있습니다.
                    if (response.status === 403) {
                        alert("답변 삭제 권한이 없습니다. (본인이 작성한 답변만 삭제 가능)");
                    } else {
                        throw new Error(`답변 삭제 실패! 상태 코드: ${response.status}`);
                    }
                }
                alert("답변이 삭제되었습니다.");
                location.reload(); // 페이지 새로고침하여 삭제된 답변 반영
            })
            .catch((error) => {
                console.error("답변 삭제 중 오류:", error.message);
                alert("답변 삭제에 실패했습니다: " + error.message);
            });
    }
});