import { CloseIcon, ReturnIcon } from "../../../svg"

export default function ChatSearch({ query, setQuery, matches, index, setIndex, onClose }) {
  const older = () => setIndex((index - 1 + matches.length) % matches.length)
  const newer = () => setIndex((index + 1) % matches.length)
  return (
    <div className="shrink-0 flex items-center gap-x-1 px-2 py-1.5 dark:bg-dark_bg_3 dark:text-dark_text_1">
      <input
        autoFocus
        type="text"
        enterKeyHint="search"
        aria-label="Search messages"
        placeholder="Search messages"
        className="input min-w-0 px-3"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        onKeyDown={(e) => {
          if (e.key === "Escape") onClose()
          if (e.key === "Enter" && matches.length > 0) {
            e.shiftKey ? newer() : older()
          }
        }}
      />
      {query.trim() ? (
        <span role="status" className="shrink-0 px-1 text-xs dark:text-dark_text_2">
          {matches.length > 0
            ? `${matches.length - index} of ${matches.length}`
            : "No results"}
        </span>
      ) : null}
      <button
        type="button"
        aria-label="Older match"
        className="btn shrink-0 rotate-90 disabled:opacity-40"
        disabled={matches.length === 0}
        onClick={older}
      >
        <ReturnIcon className="dark:fill-dark_svg_1" />
      </button>
      <button
        type="button"
        aria-label="Newer match"
        className="btn shrink-0 -rotate-90 disabled:opacity-40"
        disabled={matches.length === 0}
        onClick={newer}
      >
        <ReturnIcon className="dark:fill-dark_svg_1" />
      </button>
      <button
        type="button"
        aria-label="Close search"
        className="btn shrink-0"
        onClick={onClose}
      >
        <CloseIcon className="dark:fill-dark_svg_1" />
      </button>
    </div>
  )
}
