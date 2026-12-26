import { TraingleIcon } from "../../../svg"
import { capitalize } from "../../../utils/string"
import { messagePreview } from "../../../utils/chat"
import HighlightedText from "./HighlightedText"
import MessageMeta from "./MessageMeta"

export default function Message({ message, me, query, onQuoteClick }) {
  const { replyTo } = message
  return (
    <div
      className={`relative min-w-0 max-w-full dark:text-dark_text_1 p-2 rounded-lg ${
        me ? "bg-green_3" : "dark:bg-dark_bg_2"
      }`}
    >
      {replyTo ? (
        <button
          type="button"
          className="block w-full mb-1.5 px-2 py-1 text-left text-xs rounded-sm border-l-4 border-green_1 bg-black/20"
          onClick={() => onQuoteClick(replyTo._id)}
        >
          <span className="block font-bold text-green_1">
            {capitalize(replyTo.sender.name)}
          </span>
          <span className="line-clamp-2 wrap-anywhere text-dark_text_4">
            {messagePreview(replyTo)}
          </span>
        </button>
      ) : null}
      {message.deleted ? (
        <p className="text-sm italic text-dark_text_2">
          This message was deleted
        </p>
      ) : (
        <p className="text-sm whitespace-pre-wrap wrap-anywhere">
          <HighlightedText text={message.message} query={query} />
        </p>
      )}
      <MessageMeta message={message} me={me} />
      {!me ? (
        <span>
          <TraingleIcon className="dark:fill-dark_bg_2 rotate-[60deg] absolute top-[-5px] -left-1.5" />
        </span>
      ) : null}
    </div>
  )
}
