import { useEffect, useRef, useState } from "react"
import { Sidebar } from "../components/sidebar"
import { useDispatch, useSelector } from "react-redux"
import { useLocation, useNavigate } from "react-router"
import {
  closeConversation,
  getConversations,
  messageUpdated,
  receiptUpdated,
  receiveMessage,
  refreshChat,
  setActiveConversation,
  usersWentOffline,
} from "../features/chatSlice"
import { ChatContainer, WhatsappHome } from "../components/chat"
import SocketContext from "../context/SocketContext"

function Home({ socket }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.user)
  const { activeConversation, conversations } = useSelector((state) => state.chat)
  const navigate = useNavigate()
  const location = useLocation()
  const isChatEntry = Boolean(location.state?.chatOpen)
  const [onlineUsers, setOnlineUsers] = useState([])
  const onlineIds = useRef([])
  const [typing, setTyping] = useState(false)
  useEffect(() => {
    const isPhone = window.matchMedia("(width < 48rem)").matches
    if (activeConversation._id && isPhone && !isChatEntry) {
      navigate("/", { state: { chatOpen: true } })
    }
  }, [activeConversation._id])

  useEffect(() => {
    if (!isChatEntry) {
      dispatch(closeConversation())
    }
  }, [isChatEntry])

  useEffect(() => {
    if (user?.token) {
      dispatch(getConversations(user.token))
    }
  }, [user])

  useEffect(() => {
    const handleConnect = () => {
      socket.emit("join", user._id)
      dispatch(refreshChat())
    }
    // get Online user
    const handleOnlineUsers = (users) => {
      const ids = users.map((online) => online.userId)
      const gone = onlineIds.current.filter((id) => !ids.includes(id))
      if (gone.length > 0) {
        dispatch(usersWentOffline({ ids: gone, at: new Date().toISOString() }))
      }
      onlineIds.current = ids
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
      socket.emit("message received", message._id)
      dispatch(receiveMessage(message))
      setTyping((current) =>
        current === message.conversation._id ? false : current
      )
    }
    const handleMessageUpdated = (message) => {
      dispatch(messageUpdated(message))
    }
    const handleReceipt = (receipt) => {
      dispatch(
        receiptUpdated({ ...receipt, isMine: receipt.user === user._id })
      )
    }
    const handleConversationChanged = () => {
      dispatch(getConversations(user.token))
    }
    const handleTyping = (conversation) => {
      setTyping(conversation)
    }
    const handleStopTyping = (conversation) => {
      setTyping((current) => (current === conversation ? false : current))
    }
    socket.on("receive message", handleMessage)
    socket.on("message updated", handleMessageUpdated)
    socket.on("receipt", handleReceipt)
    socket.on("conversation changed", handleConversationChanged)
    socket.on("typing", handleTyping)
    socket.on("stop typing", handleStopTyping)
    return () => {
      socket.off("receive message", handleMessage)
      socket.off("message updated", handleMessageUpdated)
      socket.off("receipt", handleReceipt)
      socket.off("conversation changed", handleConversationChanged)
      socket.off("typing", handleTyping)
      socket.off("stop typing", handleStopTyping)
    }
  }, [])

  const conversationIds = conversations.map((c) => c._id).sort().join()
  useEffect(() => {
    const joinRooms = () => {
      conversationIds
        .split(",")
        .filter(Boolean)
        .forEach((id) => socket.emit("join conversation", id))
    }
    if (socket.connected) joinRooms()
    socket.on("connect", joinRooms)
    return () => socket.off("connect", joinRooms)
  }, [conversationIds])

  useEffect(() => {
    const openFromNotification = ({ data }) => {
      const conversation = conversations.find(
        (c) => c._id === data?.conversationId
      )
      if (conversation) dispatch(setActiveConversation(conversation))
    }
    navigator.serviceWorker?.addEventListener("message", openFromNotification)
    return () =>
      navigator.serviceWorker?.removeEventListener(
        "message",
        openFromNotification
      )
  }, [conversations])

  return (
    <div className="h-dvh dark:bg-dark_bg_1 flex items-center justify-center  overflow-hidden">
      {/* Container */}
      <div className="container flex h-full">
        {/* Side bar */}
        <Sidebar onlineUsers={onlineUsers} typing={typing} />
        {activeConversation._id ? (
          <ChatContainer
            key={activeConversation._id}
            onlineUsers={onlineUsers} typing={typing} />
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
