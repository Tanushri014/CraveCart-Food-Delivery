import { Navigate } from "react-router";
import { isLoggedIn } from "../features/auth/token";

function ProtectedRoute({ children }) {
  return isLoggedIn() ? children : <Navigate to="/login" replace />;
}

export default ProtectedRoute;