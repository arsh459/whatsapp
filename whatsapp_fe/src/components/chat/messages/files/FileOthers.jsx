import { useEffect } from "react"
import { DownloadIcon } from "../../../../svg"
import { useState } from "react"

export default function FileOthers({ file, type }) {
  // const [downloadUrl, setDownloadUrl] = useState(null)
  useEffect(() => {})
  return (
    <div className="bg-green_4 p-2 rounded-lg">
      <div className="flex justify-between gap-x-4 sm:gap-x-8">
        <div className="min-w-0 flex items-center gap-2">
          <img src={`../../../../images/file/${type}.png`} alt="" className="shrink-0" />
          <div className="min-w-0 flex flex-col gap-2">
            <h1 className="wrap-anywhere">
              {file.original_filename}.{file.public_id.split(".")[1]}
            </h1>
            <span className="text-sm">
              {type} - {file.bytes}B
            </span>
          </div>
        </div>
        <a
          className="shrink-0"
          href={file.secure_url}
          target="_blank"
          download={`${file.original_filename}.${file.public_id.split(".")[1]}`}
        >
          <DownloadIcon />
        </a>
      </div>
    </div>
  )
}
