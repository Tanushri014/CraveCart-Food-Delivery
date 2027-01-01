import { useEffect, useState } from "react";

import client from "../../api/client";
import "./restaurant.css";
import { Link, useSearchParams } from "react-router";
const time = (t) => t?.slice(0, 5);

function Results({ city, onRetry }) {
  const [state, setState] = useState({ loading: true, list: [], error: "" });

  useEffect(() => {
    const controller = new AbortController();
    client.get("/restaurants", { params: { city }, signal: controller.signal })
      .then(({ data }) => setState({ loading: false, list: data, error: "" }))
      .catch((err) => {
        if (controller.signal.aborted) return;
        const error = !err.response || err.response.status >= 500
          ? "Service is unavailable. Please try again shortly."
          : "Could not load restaurants.";
        setState({ loading: false, list: [], error });
      });
    return () => controller.abort();
  }, [city]);

  if (state.loading) return <p>Loading...</p>;
  if (state.error) return <p className="error">{state.error} <button onClick={onRetry}>Retry</button></p>;
  if (!state.list.length) return <p>No restaurants found in {city}.</p>;

  return (
    <div className="grid">
      {state.list.map((r) => (
       <Link className="card" key={r.id} to={`/restaurants/${r.id}`}>
  {r.imageUrl && <img src={r.imageUrl} alt={r.name} />}
  <h3>{r.name}</h3>
  <p>{r.description}</p>
  <p>{r.address}, {r.city}</p>
  <p>{time(r.openingTime)} to {time(r.closingTime)}</p>
</Link>
      ))}
    </div>
  );
}

function RestaurantListPage() {
  const [params, setParams] = useSearchParams();
  const city = params.get("city") ?? "Pune";
  const [attempt, setAttempt] = useState(0);

  const search = (e) => {
    e.preventDefault();
    const value = new FormData(e.target).get("city").trim();
    if (!value) return;
    setParams({ city: value });
    setAttempt((a) => a + 1);
  };

  return (
    <section className="page">
      <h1>Restaurants</h1>
      <form onSubmit={search} key={city}>
        <input name="city" defaultValue={city} placeholder="City" />
        <button>Search</button>
      </form>
      <Results key={`${city}-${attempt}`} city={city} onRetry={() => setAttempt((a) => a + 1)} />
    </section>
  );
}

export default RestaurantListPage;