document.addEventListener("DOMContentLoaded", () => {
    const API_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io";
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

    fetch(`/api/questions/${postId}`)
        .then((response) => {
            if (!response.ok) {
                throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
            }
            return response.json();
        })
        .then((data) => {
            console.log("받은 데이터:", data);

            if (!data || !data.question || data.question.length === 0) {
                postContainer.innerHTML = "해당 게시글을 찾을 수 없습니다.";
                return;
            }

            const post = data.question[0];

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
            author.textContent = ` ${post.name}`;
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

            // 질문 관리 버튼 (수정/삭제)
            const questionButtons = document.createElement("div");
            questionButtons.classList.add("question-buttons-container");

            const editQuestionButton = document.createElement("button");
            editQuestionButton.textContent = "질문 수정";
            editQuestionButton.onclick = () => {
                fetch("/api/auth/status")
                    .then(response => response.json())
                    .then(data => {
                        if (!data.authenticated) {
                            alert("로그인이 필요합니다!");
                            window.location.href = "/users/login"; // 로그인 페이지로 이동
                        } else {
                            const roles = data.roles || [];
                            if (roles.includes("ADMIN")) {
                                const postId = urlParams.get("id"); // 현재 페이지의 id 값 가져오기
                                if (postId) {
                                    window.location.href = `/html/QA/writingEdit.html?id=${post.questionKey}`;
                                } else {
                                    alert("질문 ID를 찾을 수 없습니다.");
                                }
                            }else {
                                alert("권한이 없습니다.");
                                window.history.back(); // 이전 페이지로 돌아감
                            }
                        }
                    })
                    .catch(error => console.error("Error:", error));
            };
            const deleteQuestionButton = document.createElement("button");
            deleteQuestionButton.textContent = "질문 삭제";
            deleteQuestionButton.onclick = () => deleteQuestion(post.questionKey);

            questionButtons.appendChild(editQuestionButton);
            questionButtons.appendChild(deleteQuestionButton);

            postDiv.appendChild(title);
            postDiv.appendChild(authorAndDateDiv);
            postDiv.appendChild(content);
            postDiv.appendChild(questionButtons); // 질문 수정/삭제 버튼을 질문 컨테이너 내부로 이동

            // 지식 공유 & 답변 버튼 묶기
            const shareReplyContainer = document.createElement("div");
            shareReplyContainer.classList.add("share-reply-container");

            const shareKnowledge = document.createElement("div");
            shareKnowledge.classList.add("share-knowledge");
            shareKnowledge.textContent = "당신의 지식을 공유해주세요";

            // 나도 답변하기를 설명하는 div class
            const replyButton = document.createElement("button");
            replyButton.textContent = "나도 답변하기";
            replyButton.classList.add("reply-button");
            replyButton.id = "reply-button";
            // 버튼 클릭 시 writing.html로 이동

            replyButton.addEventListener("click", () => {
                fetch("/api/auth/status")
                    .then(response => response.json())
                    .then(data => {
                        if (!data.authenticated) {
                            alert("로그인이 필요합니다!");
                            window.location.href = "/users/login"; // 로그인 페이지로 이동
                        } else {
                            const roles = data.roles || [];
                            if (roles.includes("ADMIN")) {
                                const postId = urlParams.get("id"); // 현재 페이지의 id 값 가져오기
                                if (postId) {
                                    window.location.href = `writingAnswer.html?id=${postId}`; // 답변 작성 페이지로 이동
                                } else {
                                    alert("질문 ID를 찾을 수 없습니다.");
                                }
                            }else {
                                alert("권한이 없습니다.");
                                window.history.back(); // 이전 페이지로 돌아감
                            }
                        }
                    })
                    .catch(error => console.error("Error:", error));
            });

            //const replyButton = document.createElement("button");
            //replyButton.textContent = "나도 답변하기";
            //replyButton.classList.add("reply-button");

            shareReplyContainer.appendChild(shareKnowledge);
            shareReplyContainer.appendChild(replyButton);

            // 댓글 영역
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
                    commenterSpan.textContent = ` ${answer.userId}`;

                    const dateSpan = document.createElement("span");
                    dateSpan.classList.add("date");
                    dateSpan.textContent = `${new Date(answer.date).toLocaleString()}`;

                    const commentTextSpan = document.createElement("h3");
                    commentTextSpan.classList.add("comment-text");
                    commentTextSpan.textContent = answer.content;

                    const deleteAnswerButton = document.createElement("button");
                    deleteAnswerButton.textContent = "답변 삭제";
                    deleteAnswerButton.onclick = () =>
                        fetch("/api/auth/status")
                            .then(response => response.json())
                            .then(data => {
                                if (!data.authenticated) {
                                    alert("로그인이 필요합니다!");
                                    window.location.href = "/users/login"; // 로그인 페이지로 이동
                                } else {
                                    const roles = data.roles || [];
                                    if (roles.includes("ADMIN")) {
                                        const postId = urlParams.get("id"); // 현재 페이지의 id 값 가져오기
                                        if (postId) {
                                            deleteAnswer(post.questionKey, answer.answerKey);
                                        } else {
                                            alert("답변 ID를 찾을 수 없습니다.");
                                        }
                                    }else {
                                        alert("권한이 없습니다.");
                                        window.history.back(); // 이전 페이지로 돌아감
                                    }
                                }
                            })
                            .catch(error => console.error("Error:", error));
                    commentDiv.appendChild(commenterSpan);
                    commentDiv.appendChild(dateSpan);
                    commentDiv.appendChild(commentTextSpan);
                    commentDiv.appendChild(deleteAnswerButton);
                    commentsSection.appendChild(commentDiv);
                });
            } else {
                commentsSection.textContent = "답변이 없습니다.";
            }

            commentsContainer.appendChild(commentsSection);

            // 요소 추가 순서
            postContainer.appendChild(categoryContainer);
            postContainer.appendChild(postDiv);
            postContainer.appendChild(shareReplyContainer);
            postContainer.appendChild(commentsContainer);
        })
        .catch((error) => {
            console.error("데이터를 가져오는 중 오류 발생:", error.message);
            postContainer.innerHTML = "게시글을 불러오는 데 문제가 발생했습니다.";
        });

    console.log(postId);


    function deleteQuestion(questionKey) {
        if (!confirm("정말 이 질문을 삭제하시겠습니까?")) return;

        fetch(`/api/question/${questionKey}`, {
            method: "DELETE",
            credentials: "include"
        })
        .then(response => {
            if (!response.ok) throw new Error("서버 오류"); // 4xx, 5xx 처리
            return response.json(); // JSON 본문 파싱
        })
        .then(data => {
            if (data.success) {
                alert("질문이 삭제되었습니다.");
                window.location.href = "/html/QA/question.html";
            } else {
                alert("질문 삭제에 실패했습니다."); // success: false인 경우
            }
        })
        .catch(error => {
            console.error("질문 삭제 중 오류:", error.message);
            alert("질문 삭제에 실패했습니다: " + error.message);
        });
    }

    function deleteAnswer(questionKey, answerKey) {
        if (!confirm("정말 이 답변을 삭제하시겠습니까?")) return;

        fetch(`/api/question/${questionKey}/answer/${answerKey}`, {
            method: "DELETE",
        })
            .then((response) => {
                if (!response.ok) throw new Error("답변 삭제 실패");
                alert("답변이 삭제되었습니다.");
                location.reload();
            })
            .catch((error) => {
                console.error("답변 삭제 중 오류:", error.message);
                alert("답변 삭제에 실패했습니다.");
            });
    }
});
