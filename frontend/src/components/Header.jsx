import "./Header.css"
import { Link } from "react-router";
import { useLocation, useNavigate } from "react-router";
import { isLoggedIn,getRole } from "../features/auth/token";


import { clearCart,useCart } from "../features/order/cartStore";
function Header(){

  useLocation(); // re-renders the header when the page changes
const navigate = useNavigate();
const { items } = useCart();
const count = items.reduce((sum, i) => sum + i.qty, 0);
const logout = () => {
  localStorage.removeItem("token");
  clearCart();
  navigate("/login");


};
const role = getRole();
const isCustomer = !role || role === "CUSTOMER";

    return (
        <header className="header">
<span className="logo">CraveCart</span>
<nav>
  <Link to="/">Home</Link>
  <Link to="/restaurants">Restaurants</Link>
  {isCustomer && <>
    <Link to="/cart">Cart{count > 0 && ` (${count})`}</Link>
    <Link to="/orders">My Orders</Link>
  </>}
  {role === "RESTAURANT_OWNER" && <Link to="/owner/orders">Restaurant orders</Link>}
  <Link to="/profile">Profile</Link>
  {isLoggedIn()
    ? <Link to="/login" onClick={(e) => { e.preventDefault(); logout(); }}>Log out</Link>
    : <Link to="/login">Log in</Link>}

    {role === "DELIVERY_PARTNER" && <Link to="/delivery">Deliveries</Link>}
{role === "RESTAURANT_OWNER" && <Link to="/owner/menu">My menu</Link>}
    {role === "RESTAURANT_OWNER" && <Link to="/owner/restaurant">My restaurant</Link>}
</nav>
        </header>



    );
}
export default Header;