// src/pages/Dashboard.jsx
import React from "react";
import { Link } from "react-router-dom";

function getUsernameFromToken() {
  try {
    const token = localStorage.getItem("token");
    if (!token) return null;
    const payload = token.split(".")[1];
    const decoded = JSON.parse(
      atob(payload.replace(/-/g, "+").replace(/_/g, "/"))
    );
    return decoded.sub || decoded.username || null;
  } catch (e) {
    console.log(e);
    return null;
  }
}

export default function Dashboard() {
  const username = getUsernameFromToken();

  return (
    <div className="container py-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h1 className="h3">Welcome{username ? `, ${username}` : ""} 👋</h1>
          <p className="text-muted mb-0">
            Use the buttons below to embed or extract hidden messages in images.
          </p>
        </div>
      </div>

      <div className="row g-4">
        <div className="col-md-6">
          <div className="card h-100 shadow-sm">
            <div className="card-body d-flex flex-column">
              <h5 className="card-title">Embed Message</h5>
              <p className="card-text text-muted flex-grow-1">
                Upload a cover image, write your secret text and download a
                stego-image with hidden data.
              </p>
              <Link
                to="/embed"
                className="btn mt-3"
                style={{ backgroundColor: "#da627d", fontWeight: "500" }}
              >
                Go to Embed
              </Link>
            </div>
          </div>
        </div>

        <div className="col-md-6">
          <div className="card h-100 shadow-sm">
            <div className="card-body d-flex flex-column">
              <h5 className="card-title">Extract Message</h5>
              <p className="card-text text-muted flex-grow-1">
                Upload a stego-image and extract the hidden message. Works for
                images created by this app.
              </p>
              <Link
                to="/extract"
                className="btn mt-3"
                style={{ backgroundColor: "#84a98c", fontWeight: "500" }}
              >
                Go to Extract
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* Optional quick links / tips */}
      <div className="mt-4">
        <div className="alert alert-info mb-0">
          Tip: PNG (lossless) works best. Make sure you are logged in (token
          stored) to use embed/extract.
        </div>
      </div>
    </div>
  );
}
