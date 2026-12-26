import { CloseIcon } from "../../../svg"
import { messagePreview } from "../../../utils/chat"
import { capitalize } from "../../../utils/string"

export default function ComposeBar({ compose, onCancel }) {
  const { mode, message } = compose
  return (
    <div className="flex items-center gap-x-2 px-2 md:px-4 pt-2 dark:bg-dark_bg_2">
      <div className="min-w-0 flex-1 px-3 py-1 text-sm rounded-sm border-l-4 border-green_1 dark:bg-dark_hover_1">
        <p className="font-bold text-green_1">
          {mode === "edit"
            ? "Edit message"
            : `Reply to ${capitalize(message.sender.name)}`}
        </p>
        <p className="truncate dark:text-dark_text_2">
          {messagePreview(message)}
        </p>
      </div>
      <button
        type="button"
        aria-label="Cancel"
        className="btn shrink-0"
        onClick={onCancel}
      >
        <CloseIcon className="dark:fill-dark_svg_1" />
      </button>
    </div>
  )
}
