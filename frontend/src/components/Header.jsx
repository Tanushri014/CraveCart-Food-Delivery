import "./Header.css"
import { Link } from "react-router";
function Header(){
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
  <Link to="/login">Log in</Link>
</nav>
        </header>



    );
}
export default Header;