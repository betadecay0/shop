// 임대 상담 신청 폼 (/rental/apply).
// 무상임대 메뉴는 안내 이미지 페이지(RentalGuide, /rental)로 바뀌었고, 이 폼은 거기서 [상담 신청하기]로 연결된다.
import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import useFetch from '../useFetch.js'
import { SubHeader } from '../components/Header.jsx'

const CUPS = ['~30잔', '30~80잔', '80~150잔', '150잔+']
const REGIONS = ['대전', '세종', '충남', '충북', '기타']
const EMPTY = { company: '', name: '', phone: '', email: '', region: '', dailyCups: CUPS[1], content: '', password: '' }

export default function Rental() {
  const location = useLocation()
  const navigate = useNavigate()
  const { data: machines } = useFetch(api.machines)

  const [form, setForm] = useState(EMPTY)
  const [machineId, setMachineId] = useState(location.state?.machineId ?? null)
  const [showDetail, setShowDetail] = useState(false) // [상세보기] 펼침
  const [privacyAgreed, setPrivacyAgreed] = useState(false)
  const [result, setResult] = useState(null) // { ok, text }

  // 머신 목록을 받아오면 첫 번째를 기본 선택 (홈에서 특정 머신을 눌러 왔으면 그걸 유지)
  useEffect(() => {
    if (machines?.length && machineId == null) setMachineId(machines[0].id)
  }, [machines, machineId])

  const selected = machines?.find((m) => m.id === machineId)

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setResult(null)
    try {
      // 문의는 종류(type)만 다르고 같은 API 로 접수한다 → 1:1 문의 게시판에 비밀글로 등록됨
      const machine = machines?.find((m) => m.id === machineId)
      const res = await api.createInquiry({
        ...form, email: form.email || null, type: 'RENTAL', machineId, privacyAgreed,
        title: `임대 상담 신청${machine ? ` (${machine.name})` : ''}`,
      })
      // 등록된 글로 이동 (답변은 이 글의 댓글로 달림)
      navigate(`/inquiries/${res.id}`, { replace: true, state: { password: form.password } }) // 뒤로가기로 신청폼에 다시 오지 않게
    } catch (err) {
      setResult({ ok: false, text: err.message })
    }
  }

  return (
    <>
      <SubHeader title="커피머신 임대 상담" />
      <form onSubmit={submit}>
        {/* 선택한 머신 설명 (기존 사이트 상품 설명) + [상세보기] 로 제품상세 이미지 */}
        {selected ? (
          <div className="mdesc">
            <b className="mdesc-name">{selected.name}</b>
            {selected.detailHtml
              // 초기 데이터는 서버에서 이스케이프한 목록 HTML
              ? <div className="detail" dangerouslySetInnerHTML={{ __html: selected.detailHtml }} />
              : selected.summary && <p className="mdesc-sum">{selected.summary}</p>}
            {selected.detailImages?.length > 0 && (
              <button type="button" className="btn" onClick={() => setShowDetail(!showDetail)}>
                {showDetail ? '상세보기 닫기 ▲' : '상세보기 ▼'}
              </button>
            )}
            {showDetail && selected.detailImages.map((src) => (
              <img key={src} src={src} alt="" loading="lazy" className="mdesc-img" />
            ))}
          </div>
        ) : (
          <div className="img rhero"><span>에스프레소머신 무상임대 안내<br />(설치 · A/S · 머신 추천)</span></div>
        )}

        <div className="sec" style={{ border: 'none', paddingBottom: 8 }}>
          <div className="sec-h"><b>관심 머신 선택</b></div>
        </div>
        <div className="hscroll">
          {machines?.map((m) => (
            <label className="mc" key={m.id}>
              <input type="radio" name="machine" checked={machineId === m.id}
                     onChange={() => { setMachineId(m.id); setShowDetail(false) }} />
              <div className="img">{m.imageUrl && <img src={m.imageUrl} alt={m.name} />}</div>
              <b>{m.name}</b>
            </label>
          ))}
        </div>

        <div className="form">
          <div className="f"><b>상호 / 기관명 *</b>
            <input className="input" name="company" required value={form.company} onChange={change} />
          </div>
          <div className="f"><b>담당자 이름 *</b>
            <input className="input" name="name" required value={form.name} onChange={change} />
          </div>
          <div className="f"><b>연락처 *</b>
            <input className="input" name="phone" type="tel" required placeholder="010-0000-0000"
                   value={form.phone} onChange={change} />
          </div>
          <div className="f"><b>이메일</b>
            <input className="input" name="email" type="email" value={form.email} onChange={change} />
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
                  <input type="radio" name="dailyCups" value={c} checked={form.dailyCups === c} onChange={change} />{c}
                </label>
              ))}
            </div>
          </div>
          <div className="f"><b>문의 내용</b>
            <textarea className="input" name="content" rows="3" value={form.content} onChange={change} />
          </div>
          <div className="f">
            <b>글 비밀번호 * <small style={{ fontWeight: 400, color: '#999' }}>(답변 확인용, 4~20자)</small></b>
            <input className="input" name="password" type="password" required minLength={4} maxLength={20}
                   value={form.password} onChange={change} />
          </div>
          <label className="check">
            <input type="checkbox" required checked={privacyAgreed} onChange={(e) => setPrivacyAgreed(e.target.checked)} />
            {' '}개인정보 수집·이용에 동의합니다 (상담 목적, 상담 완료 후 파기)
          </label>
          {result && <p className={result.ok ? 'msg ok' : 'msg'}>{result.text}</p>}
        </div>

        <div className="fixed-bottom two">
          <a href="tel:07043350118" className="btn">전화상담</a>
          <button type="submit" className="btn fill">상담 신청하기</button>
        </div>
      </form>
    </>
  )
}
