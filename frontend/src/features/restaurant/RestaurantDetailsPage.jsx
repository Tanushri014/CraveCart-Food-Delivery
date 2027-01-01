import { useEffect, useState } from "react";
import { Link, useParams } from "react-router";
import client from "../../api/client";
import "./restaurant.css";
import { addItem } from "../order/cartStore";
function Details({ id }) {
  const [state, setState] = useState({ loading: true });

  useEffect(() => {
    const controller = new AbortController();
    const options = { signal: controller.signal };
    Promise.all([
      client.get(`/restaurants/${id}`, options),
      client.get(`/restaurants/${id}/menu`, options),
    ])
      .then(([r, m]) => setState({ restaurant: r.data, menu: m.data }))
      .catch((err) => {
        if (controller.signal.aborted) return;
        const status = err.response?.status;
        setState({
          error: status === 404 || status === 400
            ? "Restaurant not found."
            : "Could not load this restaurant. Please try again.",
        });
      });
    return () => controller.abort();
  }, [id]);

  if (state.loading) return <p>Loading...</p>;
  if (state.error) return <p className="error">{state.error}</p>;

  const { restaurant: r, menu } = state;
  return (
    <>
      <h1>{r.name}</h1>
      <p>{r.address}, {r.city} · {r.openingTime.slice(0, 5)} to {r.closingTime.slice(0, 5)}</p>
      {!menu.length && <p>No dishes added yet.</p>}
      <div className="grid">
        {menu.map((d) => (
          <article className="card" key={d.id}>
            {d.imageUrl && <img src={d.imageUrl} alt={d.name} />}
            <h3>{d.name}</h3>
            <p>{d.description}</p>
            <p>{d.category}{d.quantityGrams ? ` · ${d.quantityGrams} g` : ""}</p>
            <p>₹{d.price}</p>
            {d.available
  ? <button onClick={() => addItem(r, d)}>Add to cart</button>
  : <p className="error">Sold out</p>}
           </article>
        ))}
      </div>
    </>
  );
}

function RestaurantDetailsPage() {
  const { id } = useParams();
  return (
    <section className="page">
      <Link to="/restaurants">← All restaurants</Link>
      <Details key={id} id={id} />
    </section>
  );
}

export default RestaurantDetailsPage;