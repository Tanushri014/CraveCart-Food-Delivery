import { useCallback, useEffect, useState } from "react";
import client from "../../api/client";

const reason = (e) => e.response?.data?.message ?? "Something went wrong. Please try again.";

function DeliveryPage() {
  const [status, setStatus] = useState("loading");
  const [waiting, setWaiting] = useState([]);
  const [mine, setMine] = useState([]);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    try {
      const { data } = await client.get("/orders/assigned");
     setMine(data.filter((o) => !["DELIVERED", "CANCELLED"].includes(o.status)));
      const res = await client.get("/delivery/orders/available");
      setWaiting(res.data);
      setStatus("online");
    } catch (e) {
      const code = e.response?.status;
      if (code === 404) setStatus("new");
      else if (code === 409) { setStatus("offline"); setWaiting([]); }
      else setError(reason(e));
    }
  }, []);

  useEffect(() => {
    load();
    const timer = setInterval(load, 15000);
    return () => clearInterval(timer);
  }, [load]);

  const act = async (request) => {
    setError("");
    try { await request(); } catch (e) { setError(reason(e)); }
    load();
  };

  const createProfile = (e) => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target));
    if (!data.city.trim()) return setError("City is required");
    act(() => client.post("/delivery/partners", data));
  };

  const online = (available) => act(() =>
    client.patch("/delivery/partners/me/availability", null, { params: { available } }));
  const deliver = (id, next) => act(() =>
    client.patch(`/orders/${id}/delivery-status`, null, { params: { status: next } }));

  return (
    <section className="page">
      <h1>Deliveries</h1>
      {error && <p className="error">{error}</p>}
      {status === "loading" && <p>Loading...</p>}
      {status === "new" && (
        <form onSubmit={createProfile}>
          <input name="city" placeholder="City" />{" "}
          <input name="vehicleType" placeholder="Vehicle (Bike)" />{" "}
          <button>Create profile</button>
        </form>
      )}
      {status === "offline" && <button onClick={() => online(true)}>Go online</button>}
      {status === "online" && <button onClick={() => online(false)}>Go offline</button>}

      <h2>My deliveries</h2>
      {!mine.length && <p>None right now.</p>}
      {mine.map((o) => (
        <article key={o.id}>
          <h3>#{o.id} · {o.status} · ₹{o.totalAmount}</h3>
          <p>Pick up: {o.restaurantName}, {o.restaurantAddress}</p>
          <p>Drop: {o.deliveryAddress}, {o.city} {o.receiverPhone}</p>
          {o.status === "PREPARING" && <button onClick={() => deliver(o.id, "PICKED_UP")}>Picked up</button>}
          {o.status === "PICKED_UP" && (o.paymentStatus === "PAID"
            ? <button onClick={() => deliver(o.id, "DELIVERED")}>Delivered</button>
            : <button onClick={() => act(() => client.patch(`/orders/${o.id}/payment`))}>Payment received</button>)}
        </article>
      ))}

      {status === "online" && <>
        <h2>Waiting orders</h2>
        {!waiting.length && <p>No orders waiting.</p>}
        {waiting.map((o) => (
          <p key={o.id}>#{o.id} · {o.restaurantName} → {o.deliveryAddress}{" "}
            <button onClick={() => act(() => client.post(`/delivery/orders/${o.id}/accept`))}>Accept</button></p>
        ))}
      </>}
    </section>
  );
}

export default DeliveryPage;