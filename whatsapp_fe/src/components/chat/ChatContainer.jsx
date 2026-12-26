import { useDispatch, useSelector } from "react-redux"
import ChatHeader from "./header/ChatHeader"
import ChatMessages from "./messages/ChatMessages"
import { useEffect } from "react"
import { getConversationMessages } from "../../features/chatSlice"
import { ChatActions } from "./actions"
import { checkOnlineStatus, getConversationId } from "../../utils/chat"
import FilesPreview from "./preview/files/FilesPreview"

export default function ChatContainer({ onlineUsers, typing }) {
  const dispatch = useDispatch()
  const { activeConversation, messages, files } = useSelector(
    (state) => state.chat
  )
  const { user } = useSelector((state) => state.user)
  const { token } = user
  const values = { token, convo_id: activeConversation?._id }
  useEffect(() => {
    if (activeConversation._id) {
      dispatch(getConversationMessages(values))
    }
  }, [activeConversation])
  return (
    <div className="relative min-w-0 flex-1 h-full md:border-l dark:border-l-dark_border_2 select-none ">
      {/* container */}
      <div className="h-full relative flex flex-col">
        {/* chat header */}
        <ChatHeader
          online={checkOnlineStatus(
            onlineUsers,
            user,
            activeConversation.users
          )}
        />
        {files.length > 0 ? (
          <FilesPreview />
        ) : (
          <>
            <ChatMessages typing={typing} />
            <ChatActions />
          </>
        )}
      </div>
    </div>
  )
}
