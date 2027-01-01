import "./Header.css"
import { Link } from "react-router";
import { useLocation, useNavigate } from "react-router";
import { isLoggedIn } from "../features/auth/token";
function Header(){

  useLocation(); // re-renders the header when the page changes
const navigate = useNavigate();
const logout = () => {
  localStorage.removeItem("token");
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
  <Link to="/cart">Cart</Link>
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