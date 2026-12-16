import axios from "axios";

const request = axios.create({
  baseURL: "/api",
  timeout: 10000,
});

request.interceptors.response.use(
  (response) => {
    const body = response.data;
    if (body && body.code === 0) {
      return body.data;
    }
    return Promise.reject(new Error(body?.message || "请求失败"));
  },
  (error) => {
    if (!error.response) {
      return Promise.reject(
        new Error("无法连接后端，请确认 Spring Boot 已在 8080 端口启动"),
      );
    }
    const body = error.response.data;
    const message =
      body && body.message
        ? body.message
        : `请求失败（HTTP ${error.response.status}）`;
    return Promise.reject(new Error(message));
  },
);

export default request;
