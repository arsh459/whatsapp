import FileImageVideo from "./FileImageVideo"
import FileOthers from "./FileOthers"
import MessageMeta from "../MessageMeta"

export default function FileMessage({ FileMessage, message, me }) {
  const { type, file } = FileMessage
  return (
    <div
      className={`min-w-0 max-w-full dark:text-dark_text_1 text-sm rounded-lg p-1 ${
        me ? "bg-green_3" : "dark:bg-dark_bg_2"
      }`}
    >
      {type === "IMAGE" || type === "VIDEO" ? (
        <FileImageVideo url={file.secure_url} type={type} />
      ) : (
        <FileOthers file={file} type={type} />
      )}
      <div className="pt-1 px-1">
        <MessageMeta message={message} me={me} />
      </div>
    </div>
  )
}
