import { useEffect, useState } from "react";
import client from "../../api/client";

function OrdersPage() {
  const [orders, setOrders] = useState(null);
  const [error, setError] = useState("");
const [notice, setNotice] = useState("");
const cancel = async (id) => {
  if (!window.confirm("Cancel this order?")) return;
  setNotice("");
  try {
    const { data } = await client.patch(`/orders/${id}/cancel`);
    setOrders((list) => list.map((o) => (o.id === id ? data : o)));
  } catch (e) {
    setNotice(e.response?.data?.message ?? "Could not cancel. Please try again.");
  }
};
  useEffect(() => {
    const load = () => client.get("/orders/my")
      .then(({ data }) => { setOrders(data); setError(""); })
      .catch(() => setError("Could not load your orders. Retrying..."));
    load();
    const timer = setInterval(load, 15000);
    return () => clearInterval(timer);
  }, []);

  return (
    <section className="page">
      <h1>My orders</h1>
      {notice && <p className="error">{notice}</p>}
      {error && <p className="error">{error}</p>}
      {!orders && !error && <p>Loading...</p>}
      {orders?.length === 0 && <p>No orders yet.</p>}
      {[...(orders ?? [])].sort((a, b) => b.id - a.id).map((o) => (
        <article key={o.id}>
          <h3>#{o.id} · {o.restaurantName} · {o.status}</h3>
          <p>{o.items?.map((i) => `${i.itemName} × ${i.quantity}`).join(", ")}</p>
          <p>₹{o.totalAmount}</p>
          {["PLACED", "ACCEPTED", "PARTNER_ASSIGNED"].includes(o.status) &&
  <button onClick={() => cancel(o.id)}>Cancel order</button>}
        </article>
      ))}
    </section>
  );
}

export default OrdersPage;