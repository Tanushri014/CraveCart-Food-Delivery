export function isLoggedIn() {
  const token = localStorage.getItem("token");
  if (!token) return false;
  try {
    const part = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const { exp } = JSON.parse(atob(part));
    if (exp && exp * 1000 < Date.now()) throw new Error("expired");
    return true;
  } catch {
    localStorage.removeItem("token");
    return false;
  }
}

export function getRole() {
  if (!isLoggedIn()) return null;
  const part = localStorage.getItem("token").split(".")[1];
  return JSON.parse(atob(part.replace(/-/g, "+").replace(/_/g, "/"))).role;
}