import axios from "axios";
import { getStoredToken } from "../auth/tokenStorage";

const apiClient = axios.create({
  baseURL: "http://localhost:8080/api"
})

apiClient.interceptors.request.use(config => {
    const token = getStoredToken();
    if (token) {
        config.headers = config.headers ?? {};
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
})

export default apiClient;
