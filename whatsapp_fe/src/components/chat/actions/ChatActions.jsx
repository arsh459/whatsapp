import { Attachments } from "./attachments"
import Input from "./Input"
import { SendIcon } from "../../../svg"
import ComposeBar from "./ComposeBar"
import { useEffect, useState, useRef } from "react"
import { useDispatch, useSelector } from "react-redux"
import {
  messageUpdated,
  sendMessage,
  setCompose,
} from "../../../features/chatSlice"
import { editMessage, errorMessage } from "../../../utils/api"
import { ClipLoader } from "react-spinners"
import EmojiPickerApp from "./EmojiPickerApp"

export default function ChatActions() {
  const dispatch = useDispatch()
  const { activeConversation, compose } = useSelector((state) => state.chat)
  const { user } = useSelector((state) => state.user)
  const { token } = user
  const [message, setMessage] = useState("")
  const [pending, setPending] = useState(0)
  const queue = useRef(Promise.resolve())
  const textRef = useRef()
  const [showPicker, setShowPicker] = useState(false)
  const [showAttachments, setShowAttachments] = useState(false)
  const values = {
    message,
    convo_id: activeConversation._id,
    files: [],
    token,
    reply_to: compose?.mode === "reply" ? compose.message._id : null,
  }
  const editing = compose?.mode === "edit"

  useEffect(() => {
    if (!compose) return
    if (editing) setMessage(compose.message.message)
    textRef.current.focus()
  }, [compose])

  const cancelCompose = () => {
    if (editing) setMessage("")
    dispatch(setCompose(null))
  }
  const sendMessageHandler = (e) => {
    e.preventDefault()
    if (!message.trim()) return
    setMessage("")
    setShowPicker(false)
    dispatch(setCompose(null))
    setPending((count) => count + 1)
    const previous = queue.current
    queue.current = previous.then(async () => {
      try {
        if (editing) {
          const { _id } = compose.message
          dispatch(messageUpdated(await editMessage(token, _id, message)))
        } else {
          await dispatch(sendMessage(values)).unwrap()
        }
      } catch (error) {
        setMessage((current) => current || message)
        if (compose) dispatch(setCompose(compose))
        alert(typeof error === "string" ? error : errorMessage(error))
      } finally {
        setPending((count) => count - 1)
      }
    })
  }
  return (
    <div className="shrink-0">
      {compose ? <ComposeBar compose={compose} onCancel={cancelCompose} /> : null}
      <form
        onSubmit={(e) => {
          sendMessageHandler(e)
        }}
        className="dark:bg-dark_bg_2 h-[60px] w-full flex items-center relative py-2 px-2 md:px-4 select-none "
      >
        {/* Container */}
        <div className="w-full flex items-center gap-x-1 md:gap-x-2">
          {/* icons */}
          <ul className="shrink-0 flex md:gap-x-2">
            <EmojiPickerApp
              textRef={textRef}
              message={message}
              setMessage={setMessage}
              showPicker={showPicker}
              setShowPicker={setShowPicker}
              setShowAttachments={setShowAttachments}
            />
            <Attachments
              setShowAttachments={setShowAttachments}
              showAttachments={showAttachments}
              setShowPicker={setShowPicker}
            />
          </ul>
          {/* Input */}
          <Input message={message} setMessage={setMessage} textRef={textRef} />
          {/* send button */}
          <button className="btn shrink-0" type="submit">
            {pending > 0 ? (
              <ClipLoader color="#E9EDEF" size={25} />
            ) : (
              <SendIcon className="dark:fill-dark_svg_1" />
            )}
          </button>
        </div>
      </form>
    </div>
  )
}
