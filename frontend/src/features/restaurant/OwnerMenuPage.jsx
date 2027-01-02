import { useCallback, useEffect, useState } from "react";
import client from "../../api/client";
import "../auth/auth.css";
import "./restaurant.css";

const fields = [["name", "Dish name"], ["description", "Description"], ["category", "Category"],
  ["price", "Price (₹)"], ["quantityGrams", "Quantity in grams"], ["imageUrl", "Image URL"]];
const reason = (e) => e.response?.data?.message ?? "Something went wrong. Please try again.";

function OwnerMenuPage() {
  const [menu, setMenu] = useState(null);
  const [editing, setEditing] = useState(null);
  const [formKey, setFormKey] = useState(0);
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);

  const load = useCallback(() =>
    client.get("/restaurants/mine")
      .then(({ data }) => client.get(`/restaurants/${data.id}/menu`))
      .then(({ data }) => setMenu(data))
      .catch((e) => setMessage(e.response?.status === 404
        ? "Register your restaurant first." : reason(e))), []);

  useEffect(() => { load(); }, [load]);

  const reset = (dish) => { setEditing(dish); setFormKey((k) => k + 1); };

  const submit = async (e) => {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.target));
    if (!d.name.trim() || !d.category.trim()) return setMessage("Name and category are required");
    if (!(Number(d.price) > 0)) return setMessage("Price must be more than 0");
    if (d.quantityGrams && !/^[1-9][0-9]*$/.test(d.quantityGrams))
      return setMessage("Quantity must be a whole number above 0");
    const body = { ...d, price: Number(d.price), quantityGrams: d.quantityGrams ? Number(d.quantityGrams) : null };
    setSaving(true);
    setMessage("");
    try {
      if (editing) await client.put(`/menu-items/${editing.id}`, body);
      else await client.post("/menu-items", body);
      reset(null);
      setMessage("Dish saved");
      await load();
    } catch (error) {
      setMessage(reason(error));
    } finally {
      setSaving(false);
    }
  };

  const toggle = async (dish) => {
    try {
      await client.patch(`/menu-items/${dish.id}/availability`, null,
        { params: { available: !dish.available } });
      await load();
    } catch (error) {
      setMessage(reason(error));
    }
  };
const remove = async (dish) => {
  if (!window.confirm(`Delete ${dish.name}?`)) return;
  try {
    await client.delete(`/menu-items/${dish.id}`);
    if (editing?.id === dish.id) reset(null);
    await load();
  } catch (error) {
    setMessage(reason(error));
  }
};
  return (
    <section className="page">
      <h1>My menu</h1>
      {menu?.length === 0 && <p>No dishes yet.</p>}
      <div className="grid">
        {menu?.map((d) => (
          <article className="card" key={d.id}>
             {d.imageUrl && <img src={d.imageUrl} alt={d.name} />}
            <h3>{d.name}</h3>
            <p>₹{d.price} · {d.available ? "Available" : "Sold out"}</p>
            <button onClick={() => reset(d)}>Edit</button>{" "}
            <button onClick={() => toggle(d)}>{d.available ? "Mark sold out" : "Mark available"}</button>
           {" "}<button onClick={() => remove(d)}>Delete</button>
           </article>
        ))}
      </div>
      <form className="auth-form" key={formKey} onSubmit={submit} noValidate>
        <h2>{editing ? "Edit dish" : "Add dish"}</h2>
        {fields.map(([name, label]) => (
          <input key={name} name={name} placeholder={label} defaultValue={editing?.[name] ?? ""} />
        ))}
        <button disabled={saving}>{saving ? "Saving..." : "Save dish"}</button>
        {editing && <button type="button" onClick={() => reset(null)}>Cancel</button>}
        <p>{message}</p>
      </form>
    </section>
  );
}

export default OwnerMenuPage;