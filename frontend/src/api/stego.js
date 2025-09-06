import axios from "axios";

const API = "http://localhost:8080/api/steganography";

export const embedMessage = (token, formData) =>
  axios.post(`${API}/embed`, formData, {
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "multipart/form-data",
    },
    responseType: "blob",
  });

export const extractMessage = (token, formData) =>
  axios.post(`${API}/extract`, formData, {
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "multipart/form-data",
    },
  });
