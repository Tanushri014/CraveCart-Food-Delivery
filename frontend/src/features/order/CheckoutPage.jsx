import { useEffect, useState } from "react";
import { Link } from "react-router";
import client from "../../api/client";
import { useCart, clearCart } from "./cartStore";

const reason = (e) => e.response?.data?.message ?? "Service is unavailable. Please try again.";

function Summary({ request, onPlaced }) {
  const [quote, setQuote] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const body = JSON.stringify(request);

  useEffect(() => {
    client.post("/orders/quote", JSON.parse(body))
      .then(({ data }) => setQuote(data))
      .catch((e) => setError(reason(e)));
  }, [body]);

  const place = async () => {
    setBusy(true);
    setError("");
    try {
      const { data } = await client.post("/orders", request);
      onPlaced(data);
      clearCart();
    } catch (e) {
      setError(reason(e));
      setBusy(false);
    }
  };

  if (!quote) return error ? <p className="error">{error}</p> : <p>Calculating total...</p>;
  return (
    <>
      {quote.items.map((i) => <p key={i.menuItemId}>{i.itemName} × {i.quantity}: ₹{i.itemTotal}</p>)}
      <p>Delivery charge: ₹{quote.deliveryCharge}</p>
      <h3>Total: ₹{quote.totalAmount} (pay on delivery)</h3>
      {error && <p className="error">{error}</p>}
      <button onClick={place} disabled={busy}>{busy ? "Placing..." : "Place order"}</button>
    </>
  );
}

function CheckoutPage() {
  const { restaurantId, items } = useCart();
  const [addresses, setAddresses] = useState(null);
  const [chosen, setChosen] = useState("");
  const [placed, setPlaced] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    client.get("/users/me/addresses")
      .then(({ data }) => setAddresses(data))
      .catch((e) => setError(reason(e)));
  }, []);

  if (placed) return <section className="page"><h1>Order #{placed.id} placed</h1><p>Total: ₹{placed.totalAmount}</p></section>;
  if (!items.length) return <section className="page"><p>Your cart is empty. <Link to="/restaurants">Browse restaurants</Link></p></section>;
  if (error) return <section className="page"><p className="error">{error}</p></section>;
  if (!addresses) return <section className="page"><p>Loading...</p></section>;
  if (!addresses.length) return <section className="page"><p><Link to="/profile">Add an address</Link> first.</p></section>;

  const addressId = Number(chosen || (addresses.find((a) => a.isDefault) ?? addresses[0]).id);
  const request = { restaurantId, addressId, items: items.map((i) => ({ menuItemId: i.id, quantity: i.qty })) };

  return (
    <section className="page">
      <h1>Checkout</h1>
      <select value={addressId} onChange={(e) => setChosen(e.target.value)}>
        {addresses.map((a) => <option key={a.id} value={a.id}>{a.label}: {a.addressLine}, {a.city}</option>)}
      </select>
      <Summary key={addressId} request={request} onPlaced={setPlaced} />
    </section>
  );
}

export default CheckoutPage;