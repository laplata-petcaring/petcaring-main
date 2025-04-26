// src/api.js
import axios from "axios";

const api = axios.create({
  baseURL: "https://6519e736-f2e5-4aef-a096-c0dc2ee95436.mock.pstmn.io", // 여기에 네 mock 주소!
});

export default api;
