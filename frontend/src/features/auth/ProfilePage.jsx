import { useEffect, useState } from "react";
import client from "../../api/client";
import "./auth.css";
import "../restaurant/restaurant.css";

const blank = { label: "", addressLine: "", city: "", latitude: "", longitude: "",
  receiverName: "", receiverPhone: "", isDefault: false };

const fields = [["label", "Label (Home, Office)"], ["addressLine", "Address"], ["city", "City"],
  ["latitude", "Latitude"], ["longitude", "Longitude"],
  ["receiverName", "Receiver name (optional)"], ["receiverPhone", "Receiver phone (optional)"]];

function validate(f) {
  const e = {};
  ["label", "addressLine", "city"].forEach((k) => { if (!f[k].trim()) e[k] = "This field is required"; });
  if (f.latitude === "" || !(Math.abs(Number(f.latitude)) <= 90)) e.latitude = "Enter -90 to 90";
  if (f.longitude === "" || !(Math.abs(Number(f.longitude)) <= 180)) e.longitude = "Enter -180 to 180";
  if (f.receiverPhone && !/^[0-9]{10}$/.test(f.receiverPhone)) e.receiverPhone = "Enter 10 digits";
  return e;
}

function ProfilePage() {
  const [list, setList] = useState(null);
  const [form, setForm] = useState(blank);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);
  const [version, setVersion] = useState(0);

  useEffect(() => {
    client.get("/users/me/addresses")
      .then(({ data }) => setList(data))
      .catch(() => setMessage("Could not load your addresses. Please refresh."));
  }, [version]);

  const change = (e) => {
    const { name, value, checked, type } = e.target;
    setForm((f) => ({ ...f, [name]: type === "checkbox" ? checked : value }));
  };

  const locate = () => {
    if (!navigator.geolocation) return setMessage("Location isn't supported. Enter it manually.");
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => setForm((f) => ({ ...f,
        latitude: coords.latitude.toFixed(6), longitude: coords.longitude.toFixed(6) })),
      () => setMessage("Location not available. Enter it manually."));
  };

  const submit = async (e) => {
    e.preventDefault();
    setMessage("");
    const found = validate(form);
    setErrors(found);
    if (Object.keys(found).length) return;
    setSaving(true);
    try {
      await client.post("/users/me/addresses", form);
      setForm(blank);
      setMessage("Address saved");
      setVersion((v) => v + 1);
    } catch (error) {
      setErrors(error.response?.data?.errors ?? {});
      setMessage(error.response?.data?.message ?? "Could not save the address. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="page">
      <h1>My addresses</h1>
      {list?.length === 0 && <p>No saved addresses yet.</p>}
      <div className="grid">
        {list?.map((a) => (
          <article className="card" key={a.id}>
            <h3>{a.label}{a.isDefault && " (default)"}</h3>
            <p>{a.addressLine}, {a.city}</p>
          </article>
        ))}
      </div>

      <form className="auth-form" onSubmit={submit} noValidate>
        <h2>Add address</h2>
        <button type="button" onClick={locate}>Use my current location</button>
        {fields.map(([name, label]) => (
          <div key={name}>
            <input name={name} placeholder={label} value={form[name]} onChange={change} />
            {errors[name] && <small className="error">{errors[name]}</small>}
          </div>
        ))}
        <label><input type="checkbox" name="isDefault" checked={form.isDefault} onChange={change} /> Make default</label>
        <button disabled={saving}>{saving ? "Saving..." : "Save address"}</button>
        <p>{message}</p>
      </form>
    </section>
  );
}

export default ProfilePage;