import { useCallback, useEffect, useState } from "react";
import client from "../../api/client";

const reason = (e) => e.response?.data?.message ?? "Something went wrong. Please try again.";

function OwnerOrdersPage() {
  const [orders, setOrders] = useState(null);
  const [error, setError] = useState("");

  const load = useCallback(() =>
    client.get("/restaurants/mine")
      .then(({ data }) => client.get(`/orders/restaurant/${data.id}`))
      .then(({ data }) => setOrders(data))
      .catch((e) => setError(e.response?.status === 404
        ? "Register your restaurant first." : reason(e))), []);

  useEffect(() => {
    load();
    const timer = setInterval(load, 15000);
    return () => clearInterval(timer);
  }, [load]);

  const update = async (id, status) => {
    const params = { status };
    if (status === "REJECTED") {
      params.reason = window.prompt("Reason for rejecting?")?.trim();
      if (!params.reason) return;
    }
    setError("");
    try {
      await client.patch(`/orders/${id}/restaurant-status`, null, { params });
    } catch (e) {
      setError(reason(e));
    }
    load();
  };

  return (
    <section className="page">
      <h1>Restaurant orders</h1>
      {error && <p className="error">{error}</p>}
      {orders?.length === 0 && <p>No orders yet.</p>}
      {[...(orders ?? [])].sort((a, b) => b.id - a.id).map((o) => (
        <article key={o.id}>
          <h3>#{o.id} · {o.status} · ₹{o.totalAmount}</h3>
          <p>{o.items?.map((i) => `${i.itemName} × ${i.quantity}`).join(", ")}</p>
          {o.status === "PLACED" && <>
            <button onClick={() => update(o.id, "ACCEPTED")}>Accept</button>{" "}
            <button onClick={() => update(o.id, "REJECTED")}>Reject</button>
          </>}
          {o.status === "PARTNER_ASSIGNED" &&
            <button onClick={() => update(o.id, "PREPARING")}>Start preparing</button>}
        </article>
      ))}
    </section>
  );
}

export default OwnerOrdersPage;