import { useDispatch, useSelector } from "react-redux"
import ChatHeader from "./header/ChatHeader"
import ChatSearch from "./header/ChatSearch"
import ChatMessages from "./messages/ChatMessages"
import { useEffect, useState } from "react"
import { getConversationMessages, markRead } from "../../features/chatSlice"
import { ChatActions } from "./actions"
import { searchMessages } from "../../utils/api"
import { checkOnlineStatus } from "../../utils/chat"
import FilesPreview from "./preview/files/FilesPreview"

const NO_MATCHES = []

export default function ChatContainer({ onlineUsers, typing }) {
  const dispatch = useDispatch()
  const { activeConversation, files } = useSelector((state) => state.chat)
  const { user } = useSelector((state) => state.user)
  const { token } = user
  const { _id, unread } = activeConversation
  const [focused, setFocused] = useState(document.hasFocus())
  const [searching, setSearching] = useState(false)
  const [query, setQuery] = useState("")
  const [matches, setMatches] = useState(NO_MATCHES)
  const [matchIndex, setMatchIndex] = useState(0)

  useEffect(() => {
    dispatch(getConversationMessages({ token, convo_id: _id }))
  }, [_id])

  useEffect(() => {
    const update = () => setFocused(document.hasFocus())
    window.addEventListener("focus", update)
    window.addEventListener("blur", update)
    return () => {
      window.removeEventListener("focus", update)
      window.removeEventListener("blur", update)
    }
  }, [])

  useEffect(() => {
    if (focused && unread > 0) {
      dispatch(markRead({ token, convo_id: _id }))
    }
  }, [_id, unread, focused])

  const term = searching ? query.trim() : ""
  useEffect(() => {
    setMatches(NO_MATCHES)
    setMatchIndex(0)
    if (!term) return
    let cancelled = false
    const timer = setTimeout(async () => {
      try {
        const found = await searchMessages(token, _id, term)
        if (cancelled) return
        setMatches(found.map((match) => match._id))
        setMatchIndex(Math.max(0, found.length - 1))
      } catch (error) {
        console.error(error)
      }
    }, 300)
    return () => {
      cancelled = true
      clearTimeout(timer)
    }
  }, [term])

  const closeSearch = () => {
    setSearching(false)
    setQuery("")
  }

  return (
    <div className="relative min-w-0 flex-1 h-full md:border-l dark:border-l-dark_border_2 select-none ">
      {/* container */}
      <div className="h-full relative flex flex-col">
        {/* chat header */}
        <ChatHeader
          online={checkOnlineStatus(onlineUsers, user, activeConversation)}
          onSearch={() => (searching ? closeSearch() : setSearching(true))}
        />
        {files.length > 0 ? (
          <FilesPreview />
        ) : (
          <>
            {searching ? (
              <ChatSearch
                query={query}
                setQuery={setQuery}
                matches={matches}
                index={matchIndex}
                setIndex={setMatchIndex}
                onClose={closeSearch}
              />
            ) : null}
            <ChatMessages
              typing={typing}
              query={term}
              matchId={matches[matchIndex]}
            />
            <ChatActions />
          </>
        )}
      </div>
    </div>
  )
}
