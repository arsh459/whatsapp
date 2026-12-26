import { useEffect, useState } from "react"
import { useSelector } from "react-redux"
import { errorMessage, searchUsers } from "../../utils/api"
import { capitalize } from "../../utils/string"
import UserRow from "./UserRow"

export default function UserPicker({ selected, setSelected, excludedIds = [] }) {
  const { user } = useSelector((state) => state.user)
  const [query, setQuery] = useState("")
  const [results, setResults] = useState(null)
  const [error, setError] = useState("")
  const search = query.trim()

  useEffect(() => {
    setError("")
    if (!search) {
      setResults(null)
      return
    }
    let cancelled = false
    const timer = setTimeout(async () => {
      try {
        const found = await searchUsers(user.token, search)
        if (!cancelled) setResults(found)
      } catch (err) {
        if (!cancelled) setError(errorMessage(err))
      }
    }, 300)
    return () => {
      cancelled = true
      clearTimeout(timer)
    }
  }, [search])

  const isSelected = (id) => selected.some((s) => s._id === id)
  const toggle = (person) =>
    setSelected(
      isSelected(person._id)
        ? selected.filter((s) => s._id !== person._id)
        : [...selected, person]
    )
  const available = results?.filter((r) => !excludedIds.includes(r._id))

  return (
    <div className="space-y-2">
      <input
        type="text"
        aria-label="Search people"
        placeholder="Search people by name or email"
        className="input px-3 py-2"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />
      {selected.length > 0 ? (
        <div className="flex flex-wrap gap-2">
          {selected.map((person) => (
            <button
              key={person._id}
              type="button"
              aria-label={`Remove ${person.name}`}
              className="px-3 py-1 text-sm rounded-full dark:bg-dark_hover_1"
              onClick={() => toggle(person)}
            >
              {capitalize(person.name)} ✕
            </button>
          ))}
        </div>
      ) : null}
      {error ? <p className="text-sm text-red-400">{error}</p> : null}
      {available?.length === 0 ? (
        <p className="text-sm dark:text-dark_text_2">No one found</p>
      ) : null}
      <ul>
        {available?.map((person) => (
          <UserRow key={person._id} person={person}>
            <button
              type="button"
              className={`shrink-0 px-3 py-1.5 text-sm rounded-full ${
                isSelected(person._id) ? "bg-dark_hover_1" : "bg-green_2"
              }`}
              onClick={() => toggle(person)}
            >
              {isSelected(person._id) ? "Remove" : "Add"}
            </button>
          </UserRow>
        ))}
      </ul>
    </div>
  )
}
