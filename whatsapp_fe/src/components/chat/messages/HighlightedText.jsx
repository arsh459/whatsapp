export default function HighlightedText({ text, query }) {
  if (!query) return text
  const parts = []
  const lowerText = text.toLowerCase()
  const lowerQuery = query.toLowerCase()
  let start = 0
  let index = lowerText.indexOf(lowerQuery)
  while (index !== -1) {
    const end = index + query.length
    parts.push(
      text.slice(start, index),
      <mark key={index} className="bg-yellow-300 text-black rounded-xs">
        {text.slice(index, end)}
      </mark>
    )
    start = end
    index = lowerText.indexOf(lowerQuery, end)
  }
  return [...parts, text.slice(start)]
}
