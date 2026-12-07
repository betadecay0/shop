import { createContext, useContext, useEffect, useState } from 'react'

// 장바구니: 브라우저 localStorage 에 저장해서 새로고침해도 유지된다.
// 어느 화면에서든 useCart() 로 꺼내 쓸 수 있다.

const CartContext = createContext(null)
const KEY = 'cart'

function load() {
  try {
    return JSON.parse(localStorage.getItem(KEY)) ?? []
  } catch {
    return []
  }
}

export function CartProvider({ children }) {
  const [items, setItems] = useState(load)

  useEffect(() => {
    try {
      localStorage.setItem(KEY, JSON.stringify(items))
    } catch {
      /* 저장 실패해도 화면은 동작 */
    }
  }, [items])

  // 같은 상품 + 같은 옵션이면 수량만 더한다
  const add = (product, quantity, option) => {
    setItems((prev) => {
      const found = prev.find((i) => i.product.id === product.id && i.option === option)
      if (found) {
        return prev.map((i) => (i === found ? { ...i, quantity: i.quantity + quantity } : i))
      }
      return [...prev, { product, quantity, option }]
    })
  }

  const remove = (index) => setItems((prev) => prev.filter((_, i) => i !== index))
  const clear = () => setItems([])

  return <CartContext.Provider value={{ items, add, remove, clear }}>{children}</CartContext.Provider>
}

export const useCart = () => useContext(CartContext)
