import { capitalize } from "../../utils/string"

export default function UserRow({ person, label, children }) {
  return (
    <li className="flex items-center gap-x-3 py-2">
      <img
        src={person.picture}
        alt=""
        className="shrink-0 w-10 h-10 rounded-full object-cover"
      />
      <div className="min-w-0 flex-1">
        <p className="font-bold truncate">
          {capitalize(person.name)}
          {label ? (
            <span className="ml-2 text-xs font-normal text-green_1">
              {label}
            </span>
          ) : null}
        </p>
        <p className="text-sm truncate dark:text-dark_text_2">
          {person.status}
        </p>
      </div>
      {children}
    </li>
  )
}
