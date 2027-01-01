import { useEffect, useState } from 'react'
import { api } from './api.js'
import useFetch from './useFetch.js'

// 홈 메인 배너: 관리자가 등록한 배너를 불러와 일정 시간마다 다음 장으로 넘긴다 (모바일·PC 홈이 같이 쓴다)
export default function useBanners(intervalMs) {
  const { data, loading } = useFetch(api.banners)
  const [index, setIndex] = useState(0)
  const banners = data ?? []
  const count = banners.length

  useEffect(() => {
    if (count < 2) return
    const timer = setInterval(() => setIndex((i) => (i + 1) % count), intervalMs)
    return () => clearInterval(timer)
  }, [count, intervalMs])

  return { banners, index, setIndex, loading }
}
