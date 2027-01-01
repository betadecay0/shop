import { Fragment } from 'react'
import { Route, Routes, useLocation } from 'react-router-dom'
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
import AdminBanners from './pages/admin/AdminBanners.jsx'
import Ready from './pages/Ready.jsx'
import InfoPage, { Location } from './pages/InfoPage.jsx'
import CaseList from './pages/CaseList.jsx'
import CaseDetail from './pages/CaseDetail.jsx'
import PcHeader from './components/pc/PcHeader.jsx'
import PcFooter from './components/pc/PcFooter.jsx'
import { PcSection } from './components/pc/PcSide.jsx'
import useIsPc from './useIsPc.js'

// URL ↔ 화면 연결
export default function App() {
  // PC 헤더·푸터(기존 사이트 모양)는 폭 1024px 이상에서만 보임 (pc.css). 관리자 화면에는 안 붙임.
  const isAdmin = useLocation().pathname.startsWith('/admin')
  // PC 에서 임대/판매·고객게시판 같은 하위 화면은 기존 사이트처럼 왼쪽 메뉴 안에 넣음 (홈·쇼핑몰은 각자 그림)
  const Frame = useIsPc() && !isAdmin ? PcSection : Fragment
  return (
    <div className="app">
      {!isAdmin && <PcHeader />}
      <Frame>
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
        {/* 기존 사이트 회사소개·커피이야기·설치사례 */}
        <Route path="/company/location" element={<Location />} />
        <Route path="/story" element={<InfoPage key="story" page="story" />} />
        <Route path="/story/america" element={<InfoPage key="a" page="story/america" />} />
        <Route path="/story/africa" element={<InfoPage key="f" page="story/africa" />} />
        <Route path="/story/asia" element={<InfoPage key="s" page="story/asia" />} />
        <Route path="/cases" element={<CaseList />} />
        <Route path="/cases/photos" element={<InfoPage key="p" page="cases/photos" />} />
        <Route path="/cases/photos/extractor" element={<InfoPage key="e" page="cases/photos/extractor" />} />
        <Route path="/cases/:id" element={<CaseDetail />} />
        {/* 기존 사이트 메뉴 중 아직 안 만든 화면 (내용 받으면 교체) */}
        <Route path="/ready/:key" element={<Ready />} />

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
          <Route path="banners" element={<AdminBanners />} />
        </Route>
        <Route path="*" element={<p style={{ padding: 20 }}>페이지를 찾을 수 없습니다.</p>} />
      </Routes>
      </Frame>
      {!isAdmin && <PcFooter />}
    </div>
  )
}
