import { useRef } from 'react'

const MAX_FILES = 5
const MAX_SIZE = 10 * 1024 * 1024
const ACCEPT = '.jpg,.jpeg,.png,.gif,.webp,.pdf'

// 첨부파일 고르기 (최대 5개, 10MB, 이미지·PDF). 서버도 같은 규칙으로 한 번 더 검사한다.
export default function FilePicker({ files, onChange }) {
  const input = useRef(null)

  const pick = (e) => {
    const picked = [...e.target.files]
    e.target.value = '' // 같은 파일 다시 고를 수 있게
    const tooBig = picked.find((f) => f.size > MAX_SIZE)
    if (tooBig) return alert(`10MB 이하 파일만 올릴 수 있습니다: ${tooBig.name}`)
    const next = [...files, ...picked]
    if (next.length > MAX_FILES) return alert(`첨부파일은 최대 ${MAX_FILES}개까지입니다`)
    onChange(next)
  }

  return (
    <div className="files">
      {files.map((f, i) => (
        <div className="file" key={i}>
          <span>📎 {f.name} <small>({Math.ceil(f.size / 1024)}KB)</small></span>
          <button type="button" onClick={() => onChange(files.filter((_, k) => k !== i))}>✕</button>
        </div>
      ))}
      {files.length < MAX_FILES && (
        <button type="button" className="btn" style={{ padding: '8px 0', fontSize: 12 }} onClick={() => input.current.click()}>
          + 파일 첨부 (이미지·PDF, 최대 {MAX_FILES}개)
        </button>
      )}
      <input ref={input} type="file" multiple accept={ACCEPT} hidden onChange={pick} />
    </div>
  )
}
