document.addEventListener("DOMContentLoaded", () => {
  const API_URL = "https://c03c4b3a-a601-46e9-b6b4-c794a3d45023.mock.pstmn.io"; // 수정된 JSON 구조에 맞게 변경
  const postContainer = document.getElementById("my_posts-container");

  // 게시글 ID 추출 (URL에서 ?id=값)
  const urlParams = new URLSearchParams(window.location.search);
  const postId = urlParams.get("id"); // ?id=게시글ID

  // 요소가 없을 경우 오류 방지
  if (!postContainer) {
    console.error("오류: my_posts-container 요소를 찾을 수 없음!");
    return;
  }

  // API 요청
  fetch(`${API_URL}/api/question/${postId}`) // 수정된 URL 형식에 맞춰서 수정
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP 오류! 상태 코드: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      console.log("받은 데이터:", data); // 콘솔에서 데이터 확인

      if (!data || !data.question || data.question.length === 0) {
        postContainer.innerHTML = "해당 게시글을 찾을 수 없습니다.";
        return;
      }

      const post = data.question[0]; // 게시글 데이터 추출

      // 게시글 div 생성
      const postDiv = document.createElement("div");
      postDiv.classList.add("post");

      // 카테고리 정보
      const category = document.createElement("p");
      category.classList.add("category");

      // category 값에 따른 텍스트 변경
      switch (post.categoryKey) {
        case 1:
          category.textContent = "질병";
          break;
        case 2:
          category.textContent = "치료";
          break;
        case 3:
          category.textContent = "의약품";
          break;
        case 4:
          category.textContent = "건강";
          break;
        case 5:
          category.textContent = "음식";
          break;
        case 6:
          category.textContent = "여행";
          break;
        case 7:
          category.textContent = "생활";
          break;
        default:
          category.textContent = "기타"; // 기본값 설정
          break;
      }

      // 제목
      const title = document.createElement("h1");
      title.textContent = post.title;

      // 작성자와 작성일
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

      // 답변이 있다면 순회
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

      postDiv.appendChild(commentsSection);
      postContainer.appendChild(postDiv);
    })
    .catch((error) => {
      console.error("데이터를 가져오는 중 오류 발생:", error.message);
      postContainer.innerHTML = "게시글을 불러오는 데 문제가 발생했습니다.";
    });

  console.log(postId); // URL에서 ID를 제대로 가져오는지 확인
});
