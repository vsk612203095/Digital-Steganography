import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { login } from "../api/auth";

export default function Login() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await login(form);
      const token = res.data.token;
      const payload = JSON.parse(atob(token.split(".")[1]));
      const role = payload.role;
      localStorage.setItem("token", res.data.token);
      localStorage.setItem("role", role);
      navigate("/");
    } catch (err) {
      console.log(err);
      setError("Invalid username or password");
    }
  };

  return (
    <div className="d-flex justify-content-center align-items-center vh-100">
      <div className="card shadow p-4" style={{ width: "400px" }}>
        <h2
          className="text-center mb-4 fw-bold"
          style={{ color: "#023047", fontSize: "2.3rem" }}
        >
          Login
        </h2>
        {error && <div className="alert alert-danger">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <input
              type="text"
              className="form-control"
              name="username"
              value={form.username}
              placeholder="Username"
              onChange={handleChange}
              required
            />
          </div>
          <div className="mb-3">
            <input
              type="password"
              className="form-control"
              name="password"
              value={form.password}
              placeholder="Password"
              onChange={handleChange}
              required
            />
          </div>
          <button
            type="submit"
            className="btn w-100"
            style={{
              backgroundColor: "#219ebc",
              fontWeight: "500",
              fontSize: "1.3rem",
            }}
          >
            Login
          </button>
          <div className="text-center mt-3">
            <Link
              to="/register"
              className="text-decoration-none"
              style={{ color: "#023047", fontSize: "1.2rem" }}
            >
              Create an account?
            </Link>
          </div>
        </form>
      </div>
    </div>
  );
}
