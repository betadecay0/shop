import { Route, Routes } from 'react-router-dom'
import Home from './pages/Home.jsx'
import ProductList from './pages/ProductList.jsx'
import ProductDetail from './pages/ProductDetail.jsx'
import Checkout from './pages/Checkout.jsx'
import OrderComplete from './pages/OrderComplete.jsx'
import OrderLookup from './pages/OrderLookup.jsx'
import Rental from './pages/Rental.jsx'
import RentalGuide from './pages/RentalGuide.jsx'
import InquiryList from './pages/InquiryList.jsx'
import InquiryWrite from './pages/InquiryWrite.jsx'
import InquiryDetail from './pages/InquiryDetail.jsx'
import AdminLayout from './pages/admin/AdminLayout.jsx'
import AdminLogin from './pages/admin/AdminLogin.jsx'
import AdminInquiries from './pages/admin/AdminInquiries.jsx'
import AdminInquiryDetail from './pages/admin/AdminInquiryDetail.jsx'
import AdminHome from './pages/admin/AdminHome.jsx'
import AdminProducts from './pages/admin/AdminProducts.jsx'
import AdminProductForm from './pages/admin/AdminProductForm.jsx'
import AdminMachines from './pages/admin/AdminMachines.jsx'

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
        <Route path="/rental" element={<RentalGuide />} />
        {/* 기존 임대 상담 신청 폼 (안내 페이지의 [상담 신청하기]에서 연결) */}
        <Route path="/rental/apply" element={<Rental />} />
        <Route path="/inquiries" element={<InquiryList />} />
        <Route path="/inquiries/new" element={<InquiryWrite />} />
        <Route path="/inquiries/:id" element={<InquiryDetail />} />

        {/* 관리자 (로그인 필요: AdminLayout 이 확인) */}
        <Route path="/admin/login" element={<AdminLogin />} />
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<AdminHome />} />
          <Route path="inquiries" element={<AdminInquiries />} />
          <Route path="inquiries/:id" element={<AdminInquiryDetail />} />
          <Route path="products" element={<AdminProducts />} />
          <Route path="products/new" element={<AdminProductForm />} />
          <Route path="products/:id" element={<AdminProductForm />} />
          <Route path="machines" element={<AdminMachines />} />
        </Route>
        <Route path="*" element={<p style={{ padding: 20 }}>페이지를 찾을 수 없습니다.</p>} />
      </Routes>
    </div>
  )
}
