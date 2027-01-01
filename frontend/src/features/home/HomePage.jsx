import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router";
import client from "../../api/client";
import "../restaurant/restaurant.css";
import "./home.css";

const slides = [
  { title: "Hot food, delivered to your door", text: "Order from restaurants in your city", image: "/images/banners/slide-1.jpg" },
  { title: "Pay on delivery", text: "Pay when your food arrives", image: "/images/banners/slide-2.jpg" },
  { title: "Follow your order", text: "See its status under My Orders", image: "/images/banners/slide-1.jpg" },
];

function Slider() {
  const [index, setIndex] = useState(0);
  const move = (step) => setIndex((i) => (i + step + slides.length) % slides.length);

  useEffect(() => {
    const timer = setTimeout(() => setIndex((i) => (i + 1) % slides.length), 5000);
    return () => clearTimeout(timer);
  }, [index]);

  return (
    <div className="slider" style={{ backgroundImage:
  `linear-gradient(rgb(0 0 0 / .5), rgb(0 0 0 / .5)), url(${slides[index].image})` }}>
      <h1>{slides[index].title}</h1>
      <p>{slides[index].text}</p>
      <Link className="cta" to="/restaurants">Order now</Link>
      <div>
        <button aria-label="Previous slide" onClick={() => move(-1)}>‹</button>
        {slides.map((s, i) => (
          <button key={s.title} aria-label={`Slide ${i + 1}`} onClick={() => setIndex(i)}>
            {i === index ? "●" : "○"}
          </button>
        ))}
        <button aria-label="Next slide" onClick={() => move(1)}>›</button>
      </div>
    </div>
  );
}

function HomePage() {
  const [list, setList] = useState(null);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    client.get("/restaurants", { params: { city: "Pune" } })
      .then(({ data }) => setList(data))
      .catch(() => setError("Could not load restaurants. Please refresh."));
  }, []);

  const search = (e) => {
    e.preventDefault();
    const city = new FormData(e.target).get("city").trim();
    if (city) navigate(`/restaurants?city=${encodeURIComponent(city)}`);
  };

  return (
    <section className="page">
      <Slider />
      <form className="search" onSubmit={search}>
        <input name="city" placeholder="Search by city" />
        <button className="cta">Search</button>
      </form>
      <h2>Restaurants in Pune</h2>
      {error && <p className="error">{error}</p>}
      {!list && !error && <p>Loading...</p>}
      {list?.length === 0 && <p>No restaurants yet.</p>}
      <div className="grid">
        {list?.slice(0, 6).map((r) => (
          <Link className="card" key={r.id} to={`/restaurants/${r.id}`}>
            {r.imageUrl && <img src={r.imageUrl} alt="" />}
            <h3>{r.name}</h3>
            <p>{r.address}, {r.city}</p>
            <p>{r.openingTime.slice(0, 5)} to {r.closingTime.slice(0, 5)}</p>
          </Link>
        ))}
      </div>
    </section>
  );
}

export default HomePage;