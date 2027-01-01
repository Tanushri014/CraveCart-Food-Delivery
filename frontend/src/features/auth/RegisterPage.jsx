import { useState } from "react";
import client from "../../api/client";
import "./auth.css";



function validate(f) {
  const e = {};
  if (!f.name.trim()) e.name = "Name is required";
  if (!/^\S+@\S+\.\S+$/.test(f.email.trim())) e.email = "Enter a valid email";
  if (f.password.length < 8 || f.password.length > 72) e.password = "Password must be 8 to 72 characters";
  if (!/^[0-9]{10}$/.test(f.phone)) e.phone = "Enter a 10-digit phone number";
  return e;
}


function RegisterPage() {
  const [form, setForm] = useState({
    name: "", email: "", password: "", phone: "", role: "CUSTOMER",
  });
  const [message, setMessage] = useState("");
const [errors, setErrors] = useState({});
const [loading, setLoading] = useState(false);
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

 const submit = async (e) => {
  e.preventDefault();
  setMessage("");
  const found = validate(form);
  setErrors(found);
  if (Object.keys(found).length) return;

  setLoading(true);
  try {
    await client.post("/auth/register",
      { ...form, name: form.name.trim(), email: form.email.trim() },
      { timeout: 15000 });
    setMessage("Registered successfully");
  } catch (error) {
    const res = error.response;
    setErrors(res?.data?.errors ?? {});
        if (res?.status === 409){ setErrors({ email: res.data?.message });
        return;
  }
  setErrors(res?.data?.errors ?? {});
    if (!res || res.status >= 500) setMessage("Service is unavailable. Please try again shortly.");
    else setMessage(res.data?.message ?? "Registration failed. Please check your details.");
  } finally {
    setLoading(false);
  }
};

   return (
    <form className="auth-form" onSubmit={submit} noValidate>
      <h1>Create account</h1>

      <input name="name" placeholder="Name" onChange={change} />
      {errors.name && <small className="error">{errors.name}</small>}

      <input name="email" type="email" placeholder="Email" onChange={change} />
      {errors.email && <small className="error">{errors.email}</small>}

      <input name="password" type="password" placeholder="Password (min 8 characters)" onChange={change} />
      {errors.password && <small className="error">{errors.password}</small>}

      <input name="phone" type="tel" placeholder="10-digit phone" maxLength={10} onChange={change} />
      {errors.phone && <small className="error">{errors.phone}</small>}

      <select name="role" value={form.role} onChange={change}>
        <option value="CUSTOMER">Customer</option>
        <option value="RESTAURANT_OWNER">Restaurant owner</option>
        <option value="DELIVERY_PARTNER">Delivery partner</option>
      </select>

      <button disabled={loading}>{loading ? "Registering..." : "Register"}</button>
      <p>{message}</p>
    </form>
  );
}

export default RegisterPage;