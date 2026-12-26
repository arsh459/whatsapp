import { useSelector } from "react-redux"
import { capitalize } from "../../../utils/string"

export default function Reactions({ reactions }) {
  const { activeConversation } = useSelector((state) => state.chat)
  const entries = Object.entries(reactions)
  if (entries.length === 0) return null
  const emojis = [...new Set(entries.map(([, emoji]) => emoji))]
  const names = entries
    .map(([id, emoji]) => {
      const member = activeConversation.users.find((u) => u._id === id)
      return `${member ? capitalize(member.name) : "Former member"} ${emoji}`
    })
    .join(", ")
  return (
    <span
      title={names}
      className="-mt-1.5 z-10 px-1.5 py-0.5 text-sm rounded-full dark:bg-dark_bg_2 dark:text-dark_text_1 border dark:border-dark_bg_1"
    >
      {emojis.join(" ")}
      {entries.length > 1 ? ` ${entries.length}` : ""}
    </span>
  )
}
