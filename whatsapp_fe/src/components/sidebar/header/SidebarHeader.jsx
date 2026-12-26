import { useDispatch, useSelector } from "react-redux"
import { CommunityIcon, StoryIcon, DotsIcon, ChatIcon } from "../../../svg"
import { useState } from "react"
import Menu from "./Menu"
import NewGroup from "../../groups/NewGroup"

export default function SidebarHeader() {
  let { user } = useSelector((store) => {
    return store.user
  })
  const [showMenu, setShowMenu] = useState(false)
  const [creatingGroup, setCreatingGroup] = useState(false)

  return (
    <div className="h-[59px] shrink-0 dark:bg-dark_bg_2 flex items-center p16">
      {/* Container */}
      <div className="w-full flex items-center justify-between">
        {/* User image */}
        <button className="btn">
          <img
            src={user.picture}
            alt={user.name}
            className="w-full h-full rounded-full object-cover"
          />
        </button>
        {/* User icons */}
        <ul className="flex items-center gap-x-2 first-letter:5">
          <li>
            <button className="btn">
              <CommunityIcon className="dark:fill-dark_svg_1" />
            </button>
          </li>
          <li>
            <button className="btn">
              <StoryIcon className="dark:fill-dark_svg_1" />
            </button>
          </li>
          <li>
            <button className="btn">
              <ChatIcon className="dark:fill-dark_svg_1" />
            </button>
          </li>
          <li
            className="relative"
            onClick={() => {
              setShowMenu((prev) => !prev)
            }}
          >
            <button className={`btn ${showMenu ? "bg-dark_hover_1" : ""}`}>
              <DotsIcon className="dark:fill-dark_svg_1" />
            </button>
            {showMenu ? <Menu onNewGroup={() => setCreatingGroup(true)} /> : null}
          </li>
        </ul>
      </div>
      {creatingGroup ? (
        <NewGroup onClose={() => setCreatingGroup(false)} />
      ) : null}
    </div>
  )
}
