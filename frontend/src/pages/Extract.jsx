import React, { useState } from "react";
import { extractMessage } from "../api/stego";

export default function Extract() {
  const [image, setImage] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!image) {
      setError("Please upload a stego image.");
      return;
    }
    try {
      setError("");
      setLoading(true);

      const formData = new FormData();
      formData.append("image", image);

      const token = localStorage.getItem("token");
      const res = await extractMessage(token, formData);
      setMessage(res.data);
    } catch (err) {
      console.log(err);
      setError("Failed to extract message. Try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="d-flex justify-content-center align-items-center vh-100">
      <div className="card shadow p-4" style={{ width: "400px" }}>
        <h2
          className="text-center mb-4"
          style={{ color: "#354f52", fontSize: "2rem", fontWeight: "700" }}
        >
          Extract Message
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
          <button
            type="submit"
            className="btn w-100"
            style={{
              backgroundColor: "#84a98c",
              fontSize: "1.3rem",
              fontWeight: "500",
              color: "#2f3e46",
            }}
            disabled={loading}
          >
            {loading ? "Extracting" : "Extract"}
          </button>
        </form>
        {message && (
          <div className="alert alert-info mt-3">
            <strong>Hidden Message : </strong>
            {message}
          </div>
        )}
      </div>
    </div>
  );
}
