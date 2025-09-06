import axios from "axios";
const API = "http://localhost:8080/auth";

export const register = (data) => axios.post(`${API}/register`, data);
export const login = (data) => axios.post(`${API}/login`, data);
