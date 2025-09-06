import React, { useState } from "react";
import { embedMessage } from "../api/stego";

export default function Embed() {
  const [image, setImage] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!image || !message) {
      setError("Please select an image and enter a message");
      return;
    }

    try {
      setError("");
      setLoading(true);
      const formData = new FormData();
      formData.append("image", image);
      formData.append("message", message);

      const token = localStorage.getItem("token");
      const res = await embedMessage(token, formData);

      // Download stego image
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", "stego.png");
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (err) {
      console.log(err);
      setError("Failed to embed message. Try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="d-flex justify-content-center align-items-center vh-100">
      <div className="card shadow p-4" style={{ width: "400px" }}>
        <h2
          className="text-center mb-4"
          style={{ color: "#a53860", fontSize: "2rem", fontWeight: "700" }}
        >
          Embed Message
        </h2>
        {error && <div className="alert alert-danger">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <input
              type="file"
              accept="image/*"
              className="form-control"
              onChange={(e) => setImage(e.target.files[0])}
              required
            />
          </div>
          <div className="mb-3">
            <input
              type="text"
              className="form-control"
              placeholder="Enter your secret message"
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              required
            />
          </div>
          <button
            type="submit"
            className="btn w-100"
            style={{
              backgroundColor: "#da627d",
              fontSize: "1.3rem",
              fontWeight: "500",
              color: "#450920",
            }}
            disabled={loading}
          >
            {loading ? "Embedding..." : "Embed"}
          </button>
        </form>
      </div>
    </div>
  );
}
