import { useState } from "react"
import { useDispatch, useSelector } from "react-redux"
import { useLocation, useNavigate } from "react-router"
import { closeConversation } from "../../../features/chatSlice"
import { DotsIcon, ReturnIcon, SearchLargeIcon } from "../../../svg"
import GroupInfo from "../../groups/GroupInfo"
import { capitalize } from "../../../utils/string"
import {
  formatLastSeen,
  getConversationName,
  getConversationPicture,
  getOtherMember,
} from "../../../utils/chat"

export default function ChatHeader({ online, onSearch }) {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useSelector((state) => state.user)
  const { activeConversation } = useSelector((state) => state.chat)
  const [showInfo, setShowInfo] = useState(false)
  const { isGroup, users } = activeConversation
  const name = getConversationName(user, activeConversation)
  const subtitle = isGroup
    ? users.map((member) => capitalize(member.name)).join(", ")
    : online
      ? "online"
      : formatLastSeen(getOtherMember(user, activeConversation).lastSeenAt)
  const goBack = () => {
    if (location.state?.chatOpen) {
      navigate(-1)
    } else {
      dispatch(closeConversation())
    }
  }
  return (
    <div className="h-[59px] shrink-0 dark:bg-dark_bg_2 flex items-center px-2 md:px-4 select-none">
      <div className="w-full flex items-center justify-between">
        {/* left */}
        <div className="min-w-0 flex items-center gap-x-2 md:gap-x-4">
          <button
            type="button"
            aria-label="Back to chats"
            className="btn shrink-0 md:hidden"
            onClick={goBack}
          >
            <ReturnIcon className="dark:fill-dark_svg_1" />
          </button>
          <button
            type="button"
            className="min-w-0 flex items-center gap-x-2 md:gap-x-4 text-left disabled:cursor-default"
            aria-label={isGroup ? `Group info for ${name}` : name}
            disabled={!isGroup}
            onClick={() => setShowInfo(true)}
          >
            <img
              src={getConversationPicture(user, activeConversation)}
              alt=""
              className="shrink-0 w-[40px] h-[40px] rounded-full object-cover"
            />
            <span className="min-w-0 flex flex-col">
              <span className="dark:text-white text-md font-bold truncate">
                {name}
              </span>
              <span className="text-xs dark:text-dark_svg_2 truncate">
                {subtitle}
              </span>
            </span>
          </button>
        </div>
        {/* right */}
        <ul className="shrink-0 flex items-center md:gap-x-2.5">
          <li>
            <button
              type="button"
              aria-label="Search messages"
              className="btn"
              onClick={onSearch}
            >
              <SearchLargeIcon className="dark:fill-dark_svg_1" />
            </button>
          </li>
          <li>
            <button className="btn">
              <DotsIcon className="dark:fill-dark_svg_1" />
            </button>
          </li>
        </ul>
      </div>
      {showInfo ? <GroupInfo onClose={() => setShowInfo(false)} /> : null}
    </div>
  )
}
