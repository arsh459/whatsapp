import { memo } from "react"
import { capitalize } from "../../../utils/string"
import FileMessage from "./files/FileMessage"
import Message from "./Message"
import MessageMenu from "./MessageMenu"
import Reactions from "./Reactions"

function MessageRow({ message, me, showSender, query, highlighted, onQuoteClick }) {
  return (
    <div
      id={`message-${message._id}`}
      className={`group/message flex items-center mt-2 rounded-lg transition-colors duration-300 ${
        me ? "flex-row-reverse" : ""
      } ${highlighted ? "bg-green_1/25" : ""}`}
    >
      <div
        className={`min-w-0 max-w-[85%] sm:max-w-sm lg:max-w-md flex flex-col gap-y-1 ${
          me ? "items-end" : "items-start"
        }`}
      >
        {showSender ? (
          <span className="px-1 text-xs font-bold text-green_1">
            {capitalize(message.sender.name)}
          </span>
        ) : null}
        {message.files.map((file, index) => (
          <FileMessage FileMessage={file} message={message} key={index} me={me} />
        ))}
        {message.message || message.deleted || message.replyTo ? (
          <Message
            message={message}
            me={me}
            query={query}
            onQuoteClick={onQuoteClick}
          />
        ) : null}
        <Reactions reactions={message.reactions} />
      </div>
      {message.deleted ? null : <MessageMenu message={message} me={me} />}
    </div>
  )
}

export default memo(MessageRow)
