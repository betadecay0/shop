import { Route, Routes } from 'react-router-dom'
import Home from './pages/Home.jsx'
import ProductList from './pages/ProductList.jsx'
import ProductDetail from './pages/ProductDetail.jsx'
import Checkout from './pages/Checkout.jsx'
import OrderComplete from './pages/OrderComplete.jsx'
import OrderLookup from './pages/OrderLookup.jsx'
import Rental from './pages/Rental.jsx'
import InquiryList from './pages/InquiryList.jsx'
import InquiryWrite from './pages/InquiryWrite.jsx'
import InquiryDetail from './pages/InquiryDetail.jsx'

// URL ↔ 화면 연결
export default function App() {
  return (
    <div className="app">
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/products" element={<ProductList />} />
        <Route path="/products/:id" element={<ProductDetail />} />
        <Route path="/checkout" element={<Checkout />} />
        <Route path="/orders/complete" element={<OrderComplete />} />
        <Route path="/orders/lookup" element={<OrderLookup />} />
        <Route path="/rental" element={<Rental />} />
        <Route path="/inquiries" element={<InquiryList />} />
        <Route path="/inquiries/new" element={<InquiryWrite />} />
        <Route path="/inquiries/:id" element={<InquiryDetail />} />
        <Route path="*" element={<p style={{ padding: 20 }}>페이지를 찾을 수 없습니다.</p>} />
      </Routes>
    </div>
  )
}
