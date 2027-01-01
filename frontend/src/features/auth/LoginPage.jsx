import { useState } from "react";
import { Link, useNavigate } from "react-router";
import client from "../../api/client";
import "./auth.css";

function LoginPage() {
  const [form, setForm] = useState({ email: "", password: "" });
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    if (!form.email.trim() || !form.password) {
      setMessage("Enter your email and password");
      return;
    }
    setLoading(true);
    setMessage("");
    try {
      const { data } = await client.post("/auth/login",
        { ...form, email: form.email.trim() });
      localStorage.setItem("token", data.token);
      navigate("/");
    } catch (error) {
      const res = error.response;
      if (!res || res.status >= 500) setMessage("Service is unavailable. Please try again shortly.");
      else setMessage(res.data?.message ?? "Login failed. Please check your details.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form className="auth-form" onSubmit={submit} noValidate>
      <h1>Log in</h1>
      <input name="email" type="email" placeholder="Email" onChange={change} />
      <input name="password" type="password" placeholder="Password" onChange={change} />
      <button disabled={loading}>{loading ? "Logging in..." : "Log in"}</button>
      {message && <p className="error">{message}</p>}
      <p>New here? <Link to="/register">Create an account</Link></p>
    </form>
  );
}

export default LoginPage;