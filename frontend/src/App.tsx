import { Routes, Route } from "react-router-dom";

import Home from "./pages/Home";
import Header from "./components/Header.tsx";
import Products from "./pages/Products";
import ProductDetail from "./pages/ProductDetail.tsx";
import PolicyComplete from "./pages/PolicyComplete.tsx";
// import Header from "./components/Header";
// import Footer from "./components/Footer";

export default function App() {
    return (
        <>
            <Header />
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/products" element={<Products />} />
                <Route path="/products/:productId"
                       element={<ProductDetail />} />
                <Route
                        path="/policies/complete/:policyId"
                        element={<PolicyComplete />}
                        />
            </Routes>

            {/*<Footer />*/}
        </>
    );
}