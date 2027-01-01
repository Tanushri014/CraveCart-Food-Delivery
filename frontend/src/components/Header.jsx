import "./Header.css"
function Header(){
    return (
        <header className="header">
<span className="logo">CraveCart</span>
<nav>
    <a href="#">Home</a>
      <a href="#">Restaurants</a>
      <a href="#">Cart</a>
        <a href="#">My Order</a>
          <a href="#">Profile</a>
</nav>
        </header>



    );
}
export default Header;