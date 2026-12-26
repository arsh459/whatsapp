import {
  useCallback,
  useEffect,
  useLayoutEffect,
  useRef,
  useState,
} from "react"
import { useDispatch, useSelector } from "react-redux"
import { ClipLoader } from "react-spinners"
import { getOlderMessages, loadUntilMessage } from "../../../features/chatSlice"
import MessageRow from "./MessageRow"
import Typing from "./Typing"

const PAGE_SIZE = 30
const LOAD_DISTANCE = 300
const NEAR_BOTTOM = 150

export default function ChatMessages({ typing, query, matchId }) {
  const dispatch = useDispatch()
  const { messages, activeConversation, hasMoreMessages, loadingOlder } =
    useSelector((state) => state.chat)
  const { user } = useSelector((state) => state.user)
  const [quotedId, setQuotedId] = useState(null)
  const listRef = useRef()
  const nearBottom = useRef(true)
  const scrollTarget = useRef(null)
  const firstMessageId = messages[0]?._id
  const shownFirstId = useRef(firstMessageId)
  const heightBeforeUpdate = listRef.current?.scrollHeight
  const lastMessage = messages[messages.length - 1]

  useLayoutEffect(() => {
    const list = listRef.current
    if (shownFirstId.current && shownFirstId.current !== firstMessageId) {
      list.scrollTop += list.scrollHeight - heightBeforeUpdate
    }
    shownFirstId.current = firstMessageId
  }, [firstMessageId])

  useLayoutEffect(() => {
    if (nearBottom.current || lastMessage?.sender._id === user._id) {
      listRef.current.scrollTop = listRef.current.scrollHeight
    }
  }, [lastMessage?._id])

  const handleScroll = () => {
    const { scrollTop, scrollHeight, clientHeight } = listRef.current
    nearBottom.current = scrollHeight - scrollTop - clientHeight < NEAR_BOTTOM
    if (scrollTop < LOAD_DISTANCE && hasMoreMessages && !loadingOlder) {
      dispatch(getOlderMessages({ limit: PAGE_SIZE }))
    }
  }

  useEffect(handleScroll, [messages.length, hasMoreMessages])

  const keepAtBottom = () => {
    if (nearBottom.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight
    }
  }

  const scrollToMessage = useCallback(async (id) => {
    scrollTarget.current = id
    try {
      await dispatch(loadUntilMessage(id))
    } catch (error) {
      console.error(error)
    }
    requestAnimationFrame(() => {
      if (scrollTarget.current !== id) return
      document
        .getElementById(`message-${id}`)
        ?.scrollIntoView({ block: "center" })
    })
  }, [])

  useEffect(() => {
    if (matchId) scrollToMessage(matchId)
  }, [matchId])

  useEffect(() => {
    if (!quotedId) return
    const timer = setTimeout(() => setQuotedId(null), 1500)
    return () => clearTimeout(timer)
  }, [quotedId])

  const openQuoted = useCallback((id) => {
    setQuotedId(id)
    scrollToMessage(id)
  }, [])

  return (
    <div
      ref={listRef}
      onScroll={handleScroll}
      onLoadCapture={keepAtBottom}
      className="[overflow-anchor:none] flex-1 min-h-0 bg-[url('https://res.cloudinary.com/dmhcnhtng/image/upload/v1677358270/Untitled-1_copy_rpx8yb.jpg')] bg-cover bg-no-repeat scrollbar py-2 px-[5%] overflow_scrollbar_1"
    >
      {loadingOlder ? (
        <div className="h-0 flex justify-center">
          <ClipLoader color="#00a884" size={24} />
        </div>
      ) : null}
      {messages.map((message, index) => {
        const me = user._id === message.sender._id
        return (
          <MessageRow
            key={message._id}
            message={message}
            me={me}
            showSender={
              activeConversation.isGroup &&
              !me &&
              messages[index - 1]?.sender._id !== message.sender._id
            }
            query={query}
            highlighted={[matchId, quotedId].includes(message._id)}
            onQuoteClick={openQuoted}
          />
        )
      })}
      {typing === activeConversation._id ? <Typing /> : null}
    </div>
  )
}
