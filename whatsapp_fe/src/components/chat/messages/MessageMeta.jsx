import moment from "moment"
import { useSelector } from "react-redux"
import MessageTicks from "./MessageTicks"

export default function MessageMeta({ message, me }) {
  const { activeConversation } = useSelector((state) => state.chat)
  return (
    <span className="flex items-center justify-end gap-x-1 h-[18px] leading-none text-xs text-dark_text_5">
      {message.edited ? <span>edited</span> : null}
      {moment(message.createdAt).format("HH:mm")}
      {me && !message.deleted ? (
        <MessageTicks message={message} conversation={activeConversation} />
      ) : null}
    </span>
  )
}
