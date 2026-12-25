import { useEffect, useState } from "react"
import { Sidebar } from "../components/sidebar"
import { useDispatch, useSelector } from "react-redux"
import {
  getConversations,
  updateMessagesAndConversation,
} from "../features/chatSlice"
import { ChatContainer, WhatsappHome } from "../components/chat"
import SocketContext from "../context/SocketContext"

function Home({ socket }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.user)
  const { activeConversation } = useSelector((state) => state.chat)
  const [onlineUsers, setOnlineUsers] = useState([])
  const [typing, setTyping] = useState(false)
  useEffect(() => {
    if (user?.token) {
      dispatch(getConversations(user.token))
    }
  }, [user])

  useEffect(() => {
    const handleConnect = () => {
      socket.emit("join", user._id)
    }
    // get Online user
    const handleOnlineUsers = (users) => {
      setOnlineUsers(users)
    }
    socket.on("connect", handleConnect)
    socket.on("get-online-users", handleOnlineUsers)
    socket.auth = { token: user.token }
    socket.connect()
    return () => {
      socket.off("connect", handleConnect)
      socket.off("get-online-users", handleOnlineUsers)
      socket.disconnect()
    }
  }, [user])
  //listening to received messages
  useEffect(() => {
    const handleMessage = (message) => {
      dispatch(updateMessagesAndConversation(message))
    }
    const handleTyping = (conversation) => {
      setTyping(conversation)
    }
    const handleStopTyping = () => {
      setTyping(false)
    }
    socket.on("receive message", handleMessage)
    socket.on("typing", handleTyping)
    socket.on("stop typing", handleStopTyping)
    return () => {
      socket.off("receive message", handleMessage)
      socket.off("typing", handleTyping)
      socket.off("stop typing", handleStopTyping)
    }
  }, [])
  return (
    <div className="h-screen dark:bg-dark_bg_1 flex items-center justify-center  overflow-hidden">
      {/* Container */}
      <div className="container flex h-full">
        {/* Side bar */}
        <Sidebar onlineUsers={onlineUsers} typing={typing} />
        {activeConversation._id ? (
          <ChatContainer onlineUsers={onlineUsers} typing={typing} />
        ) : (
          <WhatsappHome />
        )}
      </div>
    </div>
  )
}

const HomeWithSocket = (props) => {
  return (
    <SocketContext.Consumer>
      {(socket) => <Home {...props} socket={socket} />}
    </SocketContext.Consumer>
  )
}
export default HomeWithSocket
