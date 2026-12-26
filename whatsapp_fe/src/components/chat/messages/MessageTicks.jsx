import { useSelector } from "react-redux"
import { SeenIcon, TickIcon } from "../../../svg"
import { getMessageStatus } from "../../../utils/chat"

const LABELS = { sent: "Sent", delivered: "Delivered", read: "Read" }

export default function MessageTicks({ message, conversation }) {
  const { user } = useSelector((state) => state.user)
  const status = getMessageStatus(message, conversation, user._id)
  const Icon = status === "sent" ? TickIcon : SeenIcon
  return (
    <span role="img" aria-label={LABELS[status]} className="shrink-0">
      <Icon
        className={status === "read" ? "fill-blue_1" : "fill-dark_svg_1"}
      />
    </span>
  )
}
