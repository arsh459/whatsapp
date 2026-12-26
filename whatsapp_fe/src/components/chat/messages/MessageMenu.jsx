import { useState } from "react"
import { useDispatch, useSelector } from "react-redux"
import { DotsIcon } from "../../../svg"
import { messageUpdated, setCompose } from "../../../features/chatSlice"
import {
  deleteMessage,
  errorMessage,
  reactToMessage,
} from "../../../utils/api"

const EMOJIS = ["👍", "❤️", "😂", "😮", "😢", "🙏"]
const MENU_WIDTH = 256
const MENU_HEIGHT = 190
const MARGIN = 8

export default function MessageMenu({ message, me }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.user)
  const [position, setPosition] = useState(null)

  const open = (e) => {
    const { left, bottom } = e.currentTarget.getBoundingClientRect()
    setPosition({
      left: Math.max(
        MARGIN,
        Math.min(left, window.innerWidth - MENU_WIDTH - MARGIN)
      ),
      top: Math.max(
        MARGIN,
        Math.min(bottom, window.innerHeight - MENU_HEIGHT - MARGIN)
      ),
    })
  }
  const close = () => setPosition(null)
  const update = async (request) => {
    close()
    try {
      dispatch(messageUpdated(await request))
    } catch (error) {
      alert(errorMessage(error))
    }
  }
  const react = (emoji) => {
    const next = message.reactions[user._id] === emoji ? "" : emoji
    update(reactToMessage(user.token, message._id, next))
  }
  const remove = () => {
    close()
    if (window.confirm("Delete this message for everyone?")) {
      update(deleteMessage(user.token, message._id))
    }
  }
  const compose = (mode) => {
    close()
    dispatch(setCompose({ mode, message }))
  }
  const itemClass = "w-full py-2.5 px-4 text-left hover:bg-dark_bg_3"

  return (
    <>
      <button
        type="button"
        aria-label="Message options"
        aria-haspopup="menu"
        className={`btn shrink-0 focus-visible:opacity-100 group-hover/message:opacity-100 [@media(hover:none)]:opacity-60 ${
          position ? "opacity-100" : "opacity-0"
        }`}
        onClick={open}
      >
        <DotsIcon className="dark:fill-dark_svg_1" />
      </button>
      {position ? (
        <div
          className="fixed inset-0 z-40"
          onClick={close}
          onKeyDown={(e) => e.key === "Escape" && close()}
        >
          <div
            role="menu"
            className="absolute z-50 overflow-hidden rounded-lg shadow-lg text-sm dark:bg-dark_bg_2 dark:text-dark_text_1 border dark:border-dark_border_2"
            style={{ ...position, width: MENU_WIDTH }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex justify-between p-1.5 border-b dark:border-dark_border_2">
              {EMOJIS.map((emoji) => (
                <button
                  key={emoji}
                  type="button"
                  aria-label={`React with ${emoji}`}
                  className={`w-9 h-9 text-xl rounded-full hover:bg-dark_hover_1 ${
                    message.reactions[user._id] === emoji
                      ? "bg-dark_hover_1"
                      : ""
                  }`}
                  onClick={() => react(emoji)}
                >
                  {emoji}
                </button>
              ))}
            </div>
            <button
              type="button"
              role="menuitem"
              autoFocus
              className={itemClass}
              onClick={() => compose("reply")}
            >
              Reply
            </button>
            {me && message.message ? (
              <button
                type="button"
                role="menuitem"
                className={itemClass}
                onClick={() => compose("edit")}
              >
                Edit
              </button>
            ) : null}
            {me ? (
              <button
                type="button"
                role="menuitem"
                className={`${itemClass} text-red-400`}
                onClick={remove}
              >
                Delete for everyone
              </button>
            ) : null}
          </div>
        </div>
      ) : null}
    </>
  )
}
