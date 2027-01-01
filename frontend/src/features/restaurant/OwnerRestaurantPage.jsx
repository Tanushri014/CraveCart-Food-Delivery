import { useEffect, useState } from "react";
import client from "../../api/client";
import "../auth/auth.css";
import "./restaurant.css";

const fields = [["name", "Restaurant name"], ["description", "Description (optional)"],
  ["imageUrl", "Image URL (optional)"], ["phone", "Phone"], ["address", "Address"], ["city", "City"],
  ["latitude", "Latitude"], ["longitude", "Longitude"],
  ["openingTime", "Opening time", "time"], ["closingTime", "Closing time", "time"]];
const optional = ["description", "imageUrl"];

function validate(f) {
  if (fields.some(([k]) => !optional.includes(k) && !f[k])) return "Fill in all required fields";
  if (!/^[0-9]{10}$/.test(f.phone)) return "Enter a 10-digit phone number";
  if (!(Math.abs(f.latitude) <= 90)) return "Latitude must be between -90 and 90";
  if (!(Math.abs(f.longitude) <= 180)) return "Longitude must be between -180 and 180";
  if (f.openingTime === f.closingTime) return "Opening and closing time can't be the same";
  return "";
}

function OwnerRestaurantPage() {
  const [restaurant, setRestaurant] = useState(undefined);
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    client.get("/restaurants/mine")
      .then(({ data }) => setRestaurant(data))
      .catch((e) => {
        if (e.response?.status === 404) setRestaurant(null);
        else setMessage("Could not load your restaurant. Please refresh.");
      });
  }, []);

  const submit = async (e) => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target));
    Object.keys(data).forEach((k) => { data[k] = data[k].trim(); });
    const problem = validate(data);
    if (problem) return setMessage(problem);
    setSaving(true);
    setMessage("");
    try {
      const res = restaurant
        ? await client.put(`/restaurants/${restaurant.id}`, data)
        : await client.post("/restaurants", data);
      setRestaurant(res.data);
      setMessage("Saved");
    } catch (error) {
      setMessage(error.response?.data?.message ?? "Could not save. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  if (restaurant === undefined) return <section className="page"><p>{message || "Loading..."}</p></section>;

  return (
    <form className="auth-form" onSubmit={submit} noValidate>
      <h1>{restaurant ? "My restaurant" : "Register your restaurant"}</h1>
      {fields.map(([name, label, type = "text"]) => (
        <label key={name}>{label}
          <input name={name} type={type}
            defaultValue={type === "time" ? restaurant?.[name]?.slice(0, 5) : restaurant?.[name] ?? ""} />
        </label>
      ))}
      <button disabled={saving}>{saving ? "Saving..." : "Save"}</button>
      <p>{message}</p>
    </form>
  );
}

export default OwnerRestaurantPage;