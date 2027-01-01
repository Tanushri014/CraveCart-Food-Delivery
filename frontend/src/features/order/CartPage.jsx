import { Link } from "react-router";
import { useCart, setQty, clearCart } from "./cartStore";

function CartPage() {
  const { restaurantName, items } = useCart();
  const subtotal = items.reduce((sum, i) => sum + i.price * i.qty, 0);

  if (!items.length) {
    return <section className="page"><h1>Your cart is empty</h1><Link to="/restaurants">Browse restaurants</Link></section>;
  }

  return (
    <section className="page">
      <h1>Cart · {restaurantName}</h1>
      {items.map((i) => (
        <p key={i.id}>
          {i.name} · ₹{i.price}{" "}
          <button onClick={() => setQty(i.id, i.qty - 1)}>−</button> {i.qty}{" "}
          <button onClick={() => setQty(i.id, i.qty + 1)}>+</button>{" "}
          <button onClick={() => setQty(i.id, 0)}>Remove</button>
        </p>
      ))}
      <h3>Subtotal: ₹{subtotal.toFixed(2)}</h3>
      <p><Link to="/checkout">Proceed to checkout</Link></p>
      <button onClick={clearCart}>Clear cart</button>
    </section>
  );
}

export default CartPage;