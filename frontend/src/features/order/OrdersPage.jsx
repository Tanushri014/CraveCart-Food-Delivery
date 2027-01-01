import { useEffect, useState } from "react";
import client from "../../api/client";

function OrdersPage() {
  const [orders, setOrders] = useState(null);
  const [error, setError] = useState("");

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
      {error && <p className="error">{error}</p>}
      {!orders && !error && <p>Loading...</p>}
      {orders?.length === 0 && <p>No orders yet.</p>}
      {[...(orders ?? [])].sort((a, b) => b.id - a.id).map((o) => (
        <article key={o.id}>
          <h3>#{o.id} · {o.restaurantName} · {o.status}</h3>
          <p>{o.items?.map((i) => `${i.itemName} × ${i.quantity}`).join(", ")}</p>
          <p>₹{o.totalAmount}</p>
        </article>
      ))}
    </section>
  );
}

export default OrdersPage;