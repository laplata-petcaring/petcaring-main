document.addEventListener("DOMContentLoaded", () => {
    const API_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io";
    const postContainer = document.getElementById("my_posts-container");

    const urlParams = new URLSearchParams(window.location.search);
    const postId = urlParams.get("id");

    if (!postContainer) {
        console.error("오류: my_posts-container 요소를 찾을 수 없음!");
        return;
    }

    fetch(`${API_URL}/api/question/${postId}`)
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

            // 📌 카테고리 영역 (독립적인 요소로 분리)
            const categoryContainer = document.createElement("div");
            categoryContainer.classList.add("category-container");

            const category = document.createElement("p");
            category.classList.add("category");

            switch (post.categoryKey) {
                case 1:
                    category.textContent = "카테고리: 질병";
                    break;
                case 2:
                    category.textContent = "카테고리: 치료";
                    break;
                case 3:
                    category.textContent = "카테고리: 의약품";
                    break;
                case 4:
                    category.textContent = "카테고리: 건강";
                    break;
                case 5:
                    category.textContent = "카테고리: 음식";
                    break;
                case 6:
                    category.textContent = "카테고리: 여행";
                    break;
                case 7:
                    category.textContent = "카테고리: 생활";
                    break;
                default:
                    category.textContent = "카테고리: 기타";
                    break;
            }

            categoryContainer.appendChild(category);

            // 📌 게시글 영역
            const postDiv = document.createElement("div");
            postDiv.classList.add("post");

            const title = document.createElement("h1");
            title.textContent = post.title;

            const author = document.createElement("p");
            author.textContent = `작성자: ${post.name}`;
            author.classList.add("author");

            const createdAt = document.createElement("p");
            createdAt.textContent = `작성일: ${new Date(post.date).toLocaleString()}`;
            createdAt.classList.add("created-at");

            const authorAndDateDiv = document.createElement("div");
            authorAndDateDiv.classList.add("author-and-date");
            authorAndDateDiv.appendChild(author);
            authorAndDateDiv.appendChild(createdAt);

            const content = document.createElement("h4");
            content.textContent = post.content;

            postDiv.appendChild(title);
            postDiv.appendChild(authorAndDateDiv);
            postDiv.appendChild(content);

            // 📌 댓글 영역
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
                    commenterSpan.textContent = `작성자: ${answer.userId}`;

                    const dateSpan = document.createElement("span");
                    dateSpan.classList.add("date");
                    dateSpan.textContent = `${new Date(answer.date).toLocaleString()}`;

                    const commentTextSpan = document.createElement("h3");
                    commentTextSpan.classList.add("comment-text");
                    commentTextSpan.textContent = answer.content;

                    const commentHeaderDiv = document.createElement("div");
                    commentHeaderDiv.classList.add("comment-header");
                    commentHeaderDiv.appendChild(commenterSpan);
                    commentHeaderDiv.appendChild(dateSpan);

                    commentDiv.appendChild(commentHeaderDiv);
                    commentDiv.appendChild(commentTextSpan);
                    commentsSection.appendChild(commentDiv);
                });
            } else {
                commentsSection.textContent = "답변이 없습니다.";
            }

            commentsContainer.appendChild(commentsSection);

            // 📌 최종 구조
            postContainer.appendChild(categoryContainer); // 카테고리 추가
            postContainer.appendChild(postDiv); // 게시글 추가
            postContainer.appendChild(commentsContainer); // 댓글 추가
        })
        .catch((error) => {
            console.error("데이터를 가져오는 중 오류 발생:", error.message);
            postContainer.innerHTML = "게시글을 불러오는 데 문제가 발생했습니다.";
        });

    console.log(postId);
});
