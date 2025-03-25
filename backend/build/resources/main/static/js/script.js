document.addEventListener("DOMContentLoaded", () => {
    const API_URL = "http://localhost:5000/my_posts"; // JSON Server 주소

    fetch(API_URL)
        .then((response) => {
            if (!response.ok) {
                throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
            }
            return response.json();
        })
        .then((data) => {
            console.log("받은 데이터:", data); // 콘솔에서 데이터 확인

            const postContainer = document.getElementById("my_posts-container");
            data.forEach((post) => {
                // 게시글 div 생성
                const postDiv = document.createElement("div");
                postDiv.classList.add("post");

                // 카테고리 정보
                const category = document.createElement("p");
                category.classList.add("category");

                const categoryText = document.createElement("span");
                categoryText.textContent = "카테고리  ";
                category.appendChild(categoryText); // '카테고리: ' 부분

                const categoryValue = document.createElement("span");
                categoryValue.classList.add("category-value"); // 카테고리 값
                categoryValue.textContent = post.category;
                category.appendChild(categoryValue);

                postContainer.appendChild(category);

                // 게시글 제목, 내용 추가
                const title = document.createElement("h1");
                title.textContent = `${post.title}`;
                postDiv.appendChild(title);

                // 작성자와 작성일을 같은 줄에 배치
                const author = document.createElement("p");
                author.textContent = `${post.author}`;
                author.classList.add("author");

                const createdAt = document.createElement("p");
                createdAt.textContent = `${new Date(post.created_at).toLocaleString()}`;
                createdAt.classList.add("created-at");

                const authorAndDateDiv = document.createElement("div");
                authorAndDateDiv.classList.add("author-and-date");
                authorAndDateDiv.appendChild(author);
                authorAndDateDiv.appendChild(createdAt);
                postDiv.appendChild(authorAndDateDiv);

                // 내용
                const content = document.createElement("h4");
                content.textContent = `${post.content}`;
                postDiv.appendChild(content);

                postContainer.appendChild(postDiv);

                // 답변 목록을 구분하여 출력
                const commentsSection = document.createElement("div");
                commentsSection.classList.add("comments-section");

                const commentsTitle = document.createElement("h2");
                // commentsTitle.textContent = "답변 목록"; 글자
                commentsSection.appendChild(commentsTitle);

                post.comments.forEach((comment, index) => {
                    const commentDiv = document.createElement("div");
                    commentDiv.classList.add("comment");

                    // 댓글 작성자, 날짜, 내용 순서대로 배치
                    const commentHeaderDiv = document.createElement("div");
                    commentHeaderDiv.classList.add("comment-header");

                    //작성자
                    const commenterSpan = document.createElement("span");
                    commenterSpan.classList.add("commenter");
                    commenterSpan.textContent = `${comment.commenter}`;
                    commentHeaderDiv.appendChild(commenterSpan);

                    //날짜
                    const dateSpan = document.createElement("span");
                    dateSpan.classList.add("date");
                    dateSpan.textContent = `${new Date(
                        comment.created_at
                    ).toLocaleString()}`;
                    commentHeaderDiv.appendChild(dateSpan);

                    //내용
                    const commentTextSpan = document.createElement("h3");
                    commentTextSpan.classList.add("comment-text");
                    commentTextSpan.textContent = ` ${comment.comment_text}`;

                    commentDiv.appendChild(commentHeaderDiv);
                    commentDiv.appendChild(commentTextSpan);

                    commentsSection.appendChild(commentDiv);
                });

                postContainer.appendChild(commentsSection);
            });
        })
        .catch((error) => console.error("데이터를 가져오는 중 오류 발생:", error));
});