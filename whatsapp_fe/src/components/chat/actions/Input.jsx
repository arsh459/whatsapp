import { useEffect, useRef } from "react"
import { useSelector } from "react-redux"
import SocketContext from "../../../context/SocketContext"

function Input({ message, setMessage, textRef, socket }) {
  const { activeConversation } = useSelector((state) => state.chat)
  const conversationId = activeConversation._id
  const stopTimer = useRef(null)

  const stopTyping = () => {
    if (stopTimer.current === null) return
    clearTimeout(stopTimer.current)
    stopTimer.current = null
    socket.emit("stop typing", conversationId)
  }

  useEffect(() => {
    if (!message) stopTyping()
  }, [message])

  useEffect(() => stopTyping, [])

  function onChangeHandler(e) {
    setMessage(e.target.value)
    if (stopTimer.current === null) {
      socket.emit("typing", conversationId)
    }
    clearTimeout(stopTimer.current)
    stopTimer.current = setTimeout(stopTyping, 2000)
  }
  return (
    <div className="min-w-0 w-full">
      <input
        type="text"
        ref={textRef}
        className="dark:bg-dark_hover_1 dark dark:text-dark_text_1 outline-hidden h-[45px] w-full flex-1 rounded-lg px-4"
        placeholder="Type a message"
        value={message}
        onChange={onChangeHandler}
      />
    </div>
  )
}

const InputWithSocket = (props) => {
  return (
    <SocketContext.Consumer>
      {(socket) => <Input {...props} socket={socket} />}
    </SocketContext.Consumer>
  )
}
export default InputWithSocket
