document.addEventListener("DOMContentLoaded", () => {
    const API_URL = "http://localhost:8080/questions"; // 수정된 JSON 구조에 맞게 변경
    const postContainer = document.getElementById("my_posts-container");

    // 요소가 없을 경우 오류 방지
    if (!postContainer) {
        console.error("오류: my_posts-container 요소를 찾을 수 없음!");
        return;
    }

    fetch(API_URL)
        .then((response) => {
            if (!response.ok) {
                throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
            }
            return response.json();
        })
        .then((data) => {
            console.log("받은 데이터:", data); // 콘솔에서 데이터 확인

            data.forEach((post) => {
                // 게시글 div 생성
                const postDiv = document.createElement("div");
                postDiv.classList.add("post");

                // 카테고리 정보
                const category = document.createElement("p");
                category.classList.add("category");
                category.textContent = `카테고리: ${post.categoryKey}`;

                // 제목
                const title = document.createElement("h1");
                title.textContent = post.title;

                // 작성자와 작성일
                const author = document.createElement("p");
                author.textContent = `작성자: ${post.name}`;
                author.classList.add("author");

                const createdAt = document.createElement("p");
                createdAt.textContent = `작성일: ${new Date(
                    post.date
                ).toLocaleString()}`;
                createdAt.classList.add("created-at");

                const authorAndDateDiv = document.createElement("div");
                authorAndDateDiv.classList.add("author-and-date");
                authorAndDateDiv.appendChild(author);
                authorAndDateDiv.appendChild(createdAt);

                // 내용
                const content = document.createElement("h4");
                content.textContent = post.content;

                // 게시글 div에 추가
                postDiv.appendChild(category);
                postDiv.appendChild(title);
                postDiv.appendChild(authorAndDateDiv);
                postDiv.appendChild(content);

                // 답변 섹션
                const commentsSection = document.createElement("div");
                commentsSection.classList.add("comments-section");

                //        const commentsTitle = document.createElement("h2");
                //      commentsTitle.textContent = "답변 목록";
                //    commentsSection.appendChild(commentsTitle);

                post.answerList.forEach((answer) => {
                    const commentDiv = document.createElement("div");
                    commentDiv.classList.add("comment");

                    // 작성자
                    const commenterSpan = document.createElement("span");
                    commenterSpan.classList.add("commenter");
                    commenterSpan.textContent = `작성자: ${answer.userId}`;

                    // 날짜
                    const dateSpan = document.createElement("span");
                    dateSpan.classList.add("date");
                    dateSpan.textContent = `${new Date(answer.date).toLocaleString()}`;

                    // 내용
                    const commentTextSpan = document.createElement("h3");
                    commentTextSpan.classList.add("comment-text");
                    commentTextSpan.textContent = answer.content;

                    // 댓글 div 구성
                    const commentHeaderDiv = document.createElement("div");
                    commentHeaderDiv.classList.add("comment-header");
                    commentHeaderDiv.appendChild(commenterSpan);
                    commentHeaderDiv.appendChild(dateSpan);

                    commentDiv.appendChild(commentHeaderDiv);
                    commentDiv.appendChild(commentTextSpan);
                    commentsSection.appendChild(commentDiv);
                });

                postDiv.appendChild(commentsSection);
                postContainer.appendChild(postDiv);
            });
        })
        .catch((error) => console.error("데이터를 가져오는 중 오류 발생:", error));
});