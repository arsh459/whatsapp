import { useState } from "react"
import { useSelector } from "react-redux"

import { Notifications } from "./notifications/index.js"
import { Search, SearchResults } from "./search"
import { Conversations } from "./conversations"
import SidebarHeader from "./header/SidebarHeader.jsx"

export default function Sidebar({ onlineUsers, typing }) {
  const [searchResults, setSearchResults] = useState([])
  const { activeConversation } = useSelector((state) => state.chat)
  return (
    <div
      className={`${
        activeConversation._id ? "hidden md:flex" : "flex"
      } flex-col w-full md:w-[40%] lg:w-[30%] shrink-0 h-full select-none`}
    >
      {/* Sidebar header */}
      <SidebarHeader />
      {/* Notification */}
      <Notifications />
      {/* Search bar */}
      <Search
        searchLength={searchResults.length}
        setSearchResults={setSearchResults}
        searchResults={searchResults}
      />

      {/* Conversations */}
      {searchResults.length > 0 ? (
        <>
          <SearchResults
            searchResults={searchResults}
            setSearchResults={setSearchResults}
          />
        </>
      ) : (
        <>
          <Conversations onlineUsers={onlineUsers} typing={typing} />
        </>
      )}
    </div>
  )
}
