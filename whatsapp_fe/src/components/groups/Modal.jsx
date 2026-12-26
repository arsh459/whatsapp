import { useEffect } from "react"
import { CloseIcon } from "../../svg"

export default function Modal({ title, onClose, children }) {
  useEffect(() => {
    const closeOnEscape = (e) => {
      if (e.key === "Escape") onClose()
    }
    document.addEventListener("keydown", closeOnEscape)
    return () => document.removeEventListener("keydown", closeOnEscape)
  }, [])
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 select-none"
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-label={title}
        className="w-full h-full sm:h-auto sm:max-h-[85dvh] sm:max-w-md flex flex-col sm:rounded-xl overflow-hidden dark:bg-dark_bg_1 dark:text-dark_text_1"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="h-[59px] shrink-0 flex items-center gap-x-2 px-2 dark:bg-dark_bg_2">
          <button
            type="button"
            aria-label="Close"
            className="btn"
            onClick={onClose}
          >
            <CloseIcon className="dark:fill-dark_svg_1" />
          </button>
          <h2 className="font-bold">{title}</h2>
        </div>
        <div className="min-h-0 flex-1 overflow-y-auto scrollbar p-4 space-y-4">
          {children}
        </div>
      </div>
    </div>
  )
}
