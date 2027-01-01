import { useSyncExternalStore } from "react";

const empty = { restaurantId: null, restaurantName: "", items: [] };
const listeners = new Set();
let cart = load();

function load() {
  try {
    const saved = JSON.parse(localStorage.getItem("cart"));
    return Array.isArray(saved?.items) ? saved : empty;
  } catch {
    return empty;
  }
}

function save(next) {
  cart = next.items.length ? next : empty;
  localStorage.setItem("cart", JSON.stringify(cart));
  listeners.forEach((listener) => listener());
}

const subscribe = (listener) => {
  listeners.add(listener);
  return () => listeners.delete(listener);
};

export const useCart = () => useSyncExternalStore(subscribe, () => cart);
export const clearCart = () => save(empty);

export function addItem(restaurant, dish) {
  const other = cart.items.length && cart.restaurantId !== restaurant.id;
  if (other && !window.confirm(`Clear your cart from ${cart.restaurantName}?`)) return;
  const items = other ? [] : cart.items;
  const found = items.find((i) => i.id === dish.id);
  save({
    restaurantId: restaurant.id,
    restaurantName: restaurant.name,
    items: found
      ? items.map((i) => (i.id === dish.id ? { ...i, qty: Math.min(i.qty + 1, 20) } : i))
      : [...items, { id: dish.id, name: dish.name, price: dish.price, qty: 1 }],
  });
}

export function setQty(id, qty) {
  save({
    ...cart,
    items: cart.items
      .map((i) => (i.id === id ? { ...i, qty: Math.min(qty, 20) } : i))
      .filter((i) => i.qty > 0),
  });
}