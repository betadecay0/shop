import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'

const CUPS = ['~30잔', '30~80잔', '80~150잔', '150잔+']
const REGIONS = ['서울', '경기', '인천', '기타']
const EMPTY = { company: '', phone: '', region: '', cups: CUPS[1], message: '' }

export default function Rental() {
  const location = useLocation()
  const { data: machines } = useFetch(api.machines)

  // 폼 입력값을 객체 하나로 관리
  const [form, setForm] = useState(EMPTY)
  const [machineId, setMachineId] = useState(location.state?.machineId ?? null)
  const [result, setResult] = useState(null) // { ok, text }

  // 머신 목록을 받아오면 첫 번째를 기본 선택 (홈에서 특정 머신을 눌러 왔으면 그걸 유지)
  useEffect(() => {
    if (machines?.length && machineId == null) setMachineId(machines[0].id)
  }, [machines, machineId])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setResult(null)
    try {
      await api.createRental({ ...form, machineId })
      setResult({ ok: true, text: '상담 신청이 접수되었습니다. 곧 연락드리겠습니다.' })
      setForm(EMPTY)
    } catch (err) {
      setResult({ ok: false, text: err.message })
    }
  }

  return (
    <>
      <SubHeader title="커피머신 임대 상담" />
      <form onSubmit={submit}>
        <div className="img rhero"><span>안내 영역<br />무상임대 조건 요약 (설치 · A/S · 머신 추천)</span></div>

        <div className="sec" style={{ border: 'none', paddingBottom: 8 }}>
          <div className="sec-h"><b>관심 머신 선택</b><a href="#">전체 ›</a></div>
        </div>
        <div className="hscroll">
          {machines?.map((m) => (
            <label className="mc" key={m.id}>
              <input type="radio" name="machine" checked={machineId === m.id} onChange={() => setMachineId(m.id)} />
              <div className="img"></div>
              <b>{m.name}</b><small>{m.description}</small>
            </label>
          ))}
        </div>

        <div className="form">
          <div className="f"><b>상호 / 기관명 *</b>
            <input className="input" name="company" required value={form.company} onChange={change} />
          </div>
          <div className="f"><b>연락처 *</b>
            <input className="input" name="phone" type="tel" required placeholder="010-0000-0000"
                   value={form.phone} onChange={change} />
          </div>
          <div className="f"><b>설치 지역 *</b>
            <select className="input" name="region" required value={form.region} onChange={change}>
              <option value="">선택</option>
              {REGIONS.map((r) => <option key={r}>{r}</option>)}
            </select>
          </div>
          <div className="f"><b>하루 예상 사용량</b>
            <div className="cups">
              {CUPS.map((c) => (
                <label key={c}>
                  <input type="radio" name="cups" value={c} checked={form.cups === c} onChange={change} />{c}
                </label>
              ))}
            </div>
          </div>
          <div className="f"><b>문의 내용</b>
            <textarea className="input" name="message" rows="3" value={form.message} onChange={change} />
          </div>
          {result && <p className={result.ok ? 'msg ok' : 'msg'}>{result.text}</p>}
        </div>

        <div className="fixed-bottom two">
          <a href="tel:0000000000" className="btn">전화상담</a>
          <button type="submit" className="btn fill">상담 신청하기</button>
        </div>
      </form>
    </>
  )
}
