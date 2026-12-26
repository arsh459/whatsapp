import { useDispatch, useSelector } from "react-redux"
import { useLocation, useNavigate } from "react-router"
import { closeConversation } from "../../../features/chatSlice"
import { DotsIcon, ReturnIcon, SearchLargeIcon } from "../../../svg"
import { capitalize } from "../../../utils/string"
import {
  getConversationId,
  getConversationName,
  getConversationPicture,
} from "../../../utils/chat"

export default function ChatHeader({ online }) {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const location = useLocation()
  const { user } = useSelector((state) => state.user)
  const { activeConversation } = useSelector((state) => state.chat)
  const { name, picture } = activeConversation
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
          <button className="btn shrink-0">
            <img
              src={getConversationPicture(user, activeConversation.users)}
              alt={getConversationName(user, activeConversation.users)}
              className="w-full h-full rounded-full object-cover"
            />
          </button>
          <div className="min-w-0 flex flex-col">
            <h1 className="dark:text-white text-md font-bold truncate">
              {capitalize(
                getConversationName(user, activeConversation.users).split(
                  " "
                )[0]
              )}
            </h1>
            <span className="text-xs dark:text-dark_svg_2">
              {online ? "online" : ""}
            </span>
          </div>
        </div>
        {/* right */}
        <ul className="shrink-0 flex items-center md:gap-x-2.5">
          <li>
            <button className="btn">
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
    </div>
  )
}
