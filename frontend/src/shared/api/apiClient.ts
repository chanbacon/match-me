import axios from "axios";
import { getStoredToken } from "../auth/tokenStorage";

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL + "/api"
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
