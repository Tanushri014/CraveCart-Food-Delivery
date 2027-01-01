import Header from "./components/Header";
import Footer from "./components/Footer";
import AppRoutes from "./routes/AppRoutes";
import { BrowserRouter } from "react-router";
function App() {
  return (
    <BrowserRouter>
    
    <div className="layout">
      <Header />
      <main className="content">

        <AppRoutes/>
      </main>
      <Footer />
    </div>
    
    </BrowserRouter>
    
  );
}

export default App;