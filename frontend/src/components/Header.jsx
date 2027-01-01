import "./Header.css"
import { Link } from "react-router";
import { useLocation, useNavigate } from "react-router";
import { isLoggedIn } from "../features/auth/token";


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

    return (
        <header className="header">
<span className="logo">CraveCart</span>
<nav>
    {/* <a href="#">Home</a>
      <a href="#">Restaurants</a>
      <a href="#">Cart</a>
        <a href="#">My Order</a>
          <a href="#">Profile</a> */}


          <Link to="/">Home</Link>
          <Link to="/restaurants">Restaurants</Link>
  <Link to="/cart">Cart{count >0&&`(${count})`}</Link>
  <Link to="/orders">My Orders</Link>
  <Link to="/profile">Profile</Link>
  {isLoggedIn()
  ? <Link to="/login" onClick={(e) => { e.preventDefault(); logout(); }}>Log out</Link>
  : <Link to="/login">Log in</Link>}
</nav>
        </header>



    );
}
export default Header;