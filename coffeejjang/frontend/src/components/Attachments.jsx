import { useEffect, useState } from 'react'
import { api } from '../api.js'

// 첨부파일 표시. 이미지는 미리보기, PDF 는 다운로드 링크.
// 비밀글이라 파일도 비밀번호를 보내서 받아온다 (주소만 알아서는 못 받음).
export default function Attachments({ inquiryId, password, files }) {
  if (!files?.length) return null
  return (
    <div className="atts">
      {files.map((f) => <AttachmentItem key={f.id} inquiryId={inquiryId} password={password} file={f} />)}
    </div>
  )
}

function AttachmentItem({ inquiryId, password, file }) {
  const isImage = file.contentType.startsWith('image/')
  const [url, setUrl] = useState(null)

  useEffect(() => {
    if (!isImage) return
    let objectUrl
    api.downloadAttachment(inquiryId, file.id, password)
      .then((blob) => { objectUrl = URL.createObjectURL(blob); setUrl(objectUrl) })
      .catch(() => {})
    return () => objectUrl && URL.revokeObjectURL(objectUrl)
  }, [inquiryId, file.id, password, isImage])

  const download = async () => {
    try {
      const blob = await api.downloadAttachment(inquiryId, file.id, password)
      const a = document.createElement('a')
      a.href = URL.createObjectURL(blob)
      a.download = file.name
      a.click()
      URL.revokeObjectURL(a.href)
    } catch (e) {
      alert(e.message)
    }
  }

  return (
    <div className="att">
      {isImage && url && <img src={url} alt={file.name} onClick={download} />}
      <button type="button" className="link" onClick={download}>
        📎 {file.name} <small>({Math.ceil(file.size / 1024)}KB)</small>
      </button>
    </div>
  )
}
