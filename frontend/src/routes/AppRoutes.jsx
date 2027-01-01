import Placeholder from "../components/Placeholder";
import { Routes } from "react-router";
import { Route } from "react-router";
import LoginPage from "../features/auth/LoginPage";
import RegisterPage from "../features/auth/RegisterPage";
function AppRoutes(){
return(

<Routes>
<Route path="/" element= {<Placeholder title="Home"/>}/>
<Route path="/restaurants" element={<Placeholder title="Restaurants"/>} />
 <Route path="/cart" element={<Placeholder title="Cart" />} />
      <Route path="/orders" element={<Placeholder title="My Orders" />} />
      <Route path="/profile" element={<Placeholder title="Profile" />} />
<Route path="/register" element={<RegisterPage/>}/>
<Route path="/login" element={<LoginPage />} />

</Routes>

);
}
export default AppRoutes;