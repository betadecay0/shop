import { useEffect, useState } from 'react'

// 첨부파일 표시. 이미지는 미리보기, PDF 는 다운로드 링크.
// 비밀글이라 파일도 권한 확인 후 받아온다 → load(fileId) 가 Blob 을 돌려주는 함수
//   손님: 글 비밀번호로 / 관리자: 로그인 세션으로
export default function Attachments({ files, load }) {
  if (!files?.length) return null
  return (
    <div className="atts">
      {files.map((f) => <AttachmentItem key={f.id} file={f} load={load} />)}
    </div>
  )
}

function AttachmentItem({ file, load }) {
  const isImage = file.contentType.startsWith('image/')
  const [url, setUrl] = useState(null)

  useEffect(() => {
    if (!isImage) return
    let objectUrl
    load(file.id)
      .then((blob) => { objectUrl = URL.createObjectURL(blob); setUrl(objectUrl) })
      .catch(() => {})
    return () => objectUrl && URL.revokeObjectURL(objectUrl)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [file.id, isImage])

  const download = async () => {
    try {
      const blob = await load(file.id)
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
