import { dateHandler } from "../../../utils/date"
import { useDispatch, useSelector } from "react-redux"
import MessageTicks from "../../chat/messages/MessageTicks"
import { setActiveConversation } from "../../../features/chatSlice"
import {
  getConversationName,
  getConversationPicture,
  messagePreview,
} from "../../../utils/chat"
import { capitalize } from "../../../utils/string"
export default function Conversation({ convo, online, typing }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => {
    return state.user
  })
  const { activeConversation } = useSelector((state) => {
    return state.chat
  })
  const { latestMessage, unread } = convo
  const isMine = latestMessage?.sender._id === user._id
  const senderName =
    latestMessage && convo.isGroup && !isMine && !latestMessage.deleted
      ? `${capitalize(latestMessage.sender.name)}: `
      : ""
  return (
    <li
      onClick={() => {
        dispatch(setActiveConversation(convo))
      }}
      className={`list-none h-[72px] w-full dark:bg-dark_bg_1 hover:${
        convo._id !== activeConversation._id ? "dark:bg-dark_bg_2" : ""
      } cursor-pointer dark:text-dark_text_1 px-[10px] ${
        convo._id === activeConversation._id ? "dark:bg-dark_hover_1" : ""
      }`}
    >
      {/* Container */}
      <div className="relative w-full flex items-center justify-between gap-x-3 py-[10px]">
        {/* left */}
        <div className="min-w-0 flex-1 flex items-center gap-x-3">
          {/* user picture */}
          <div
            className={`relative min-w-[50px] max-w-[50px] h-[50px] rounded-full overflow-hidden ${
              online ? "online" : ""
            }`}
          >
            <img
              src={getConversationPicture(user, convo)}
              alt="picture"
              className="w-full h-full object-cover"
            />
          </div>
          <div className="min-w-0 flex-1 flex flex-col">
            <h1 className="font-bold truncate">
              {getConversationName(user, convo)}
            </h1>
            <div className="flex items-center gap-x-1 dark:text-dark_text_2">
              <div className="min-w-0 flex-1 items-center gap-x-1 dark:text-dark_text_2">
                {typing === convo._id ? (
                  <p className="text-green_1">Typing...</p>
                ) : (
                  <div className="flex items-center gap-x-1">
                    {isMine && !latestMessage.deleted ? (
                      <MessageTicks
                        message={latestMessage}
                        conversation={convo}
                      />
                    ) : null}
                    <p className="truncate">
                      {latestMessage
                        ? `${senderName}${messagePreview(latestMessage)}`
                        : ""}
                    </p>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
        {/* right */}
        <div className="shrink-0 flex flex-col gap-y-1 items-end text-xs">
          <span className="dark:text-dark_text_2">
            {convo.latestMessage && dateHandler(convo.latestMessage?.createdAt)}
          </span>
          {unread > 0 ? (
            <span
              aria-label={`${unread} unread`}
              className="min-w-5 h-5 px-1.5 flex items-center justify-center rounded-full font-bold bg-green_1 text-dark_bg_1"
            >
              {unread > 99 ? "99+" : unread}
            </span>
          ) : null}
        </div>
      </div>
      <div className="ml-16 border-b dark:border-b-dark_border_1"></div>
    </li>
  )
}
