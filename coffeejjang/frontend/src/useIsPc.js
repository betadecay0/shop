import { useEffect, useState } from 'react'

// PC 화면 기준 폭. 이보다 넓으면 기존 사이트(coffeejjang.co.kr) 모양의 PC 화면, 좁으면 모바일 화면.
// CSS 의 @media (min-width: 1024px) 와 같은 값이어야 한다 (pc.css).
export const PC_QUERY = '(min-width: 1024px)'

export default function useIsPc() {
  const [isPc, setIsPc] = useState(() => window.matchMedia(PC_QUERY).matches)

  useEffect(() => {
    const mq = window.matchMedia(PC_QUERY)
    const onChange = (e) => setIsPc(e.matches)
    mq.addEventListener('change', onChange)
    return () => mq.removeEventListener('change', onChange)
  }, [])

  return isPc
}
