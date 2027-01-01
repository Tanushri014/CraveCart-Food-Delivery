import { Routes, Route } from "react-router";
import Placeholder from "../components/Placeholder";
import RegisterPage from "../features/auth/RegisterPage";
import LoginPage from "../features/auth/LoginPage";
import ProtectedRoute from "./ProtectedRoute";
import RestaurantDetailsPage from "../features/restaurant/RestaurantDetailsPage";
import RestaurantListPage from "../features/restaurant/RestaurantListPage";
import ProfilePage from "../features/auth/ProfilePage";
import CartPage from "../features/order/CartPage";
import OrdersPage from "../features/order/OrdersPage";
import CheckoutPage from "../features/order/CheckoutPage";
import DeliveryPage from "../features/delivery/DeliveryPage";
import OwnerOrdersPage from "../features/order/OwnerOrdersPage";
import OwnerRestaurantPage from "../features/restaurant/OwnerRestaurantPage";
import OwnerMenuPage from "../features/restaurant/OwnerMenuPage";
import HomePage from "../features/home/HomePage";
function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage/>} />
      <Route path="/restaurants" element={<RestaurantListPage/>} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/cart" element={<ProtectedRoute><CartPage/></ProtectedRoute>} />
      <Route path="/orders" element={<ProtectedRoute><OrdersPage/></ProtectedRoute>} />
      <Route path="/profile" element={<ProtectedRoute><ProfilePage/></ProtectedRoute>} />
<Route path="/owner/orders" element={<ProtectedRoute><OwnerOrdersPage /></ProtectedRoute>} />
      <Route path="/checkout" element={<ProtectedRoute><CheckoutPage /></ProtectedRoute>} />
<Route path="/restaurants/:id" element={<RestaurantDetailsPage />} />
<Route path="/delivery" element={<ProtectedRoute><DeliveryPage /></ProtectedRoute>} />

<Route path="/owner/restaurant" element={<ProtectedRoute><OwnerRestaurantPage /></ProtectedRoute>} />
 <Route path="/owner/menu" element={<ProtectedRoute><OwnerMenuPage /></ProtectedRoute>} />  
    </Routes>
  );
}

export default AppRoutes;