import { useRef, useState } from "react"
import { useDispatch, useSelector } from "react-redux"
import {
  conversationUpserted,
  getConversations,
} from "../../features/chatSlice"
import {
  addGroupMembers,
  changeGroupPicture,
  errorMessage,
  removeGroupMember,
  renameGroup,
} from "../../utils/api"
import { capitalize } from "../../utils/string"
import Modal from "./Modal"
import UserPicker from "./UserPicker"
import UserRow from "./UserRow"

export default function GroupInfo({ onClose }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.user)
  const { activeConversation: group } = useSelector((state) => state.chat)
  const [name, setName] = useState(group.name)
  const [added, setAdded] = useState([])
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState("")
  const pictureRef = useRef()
  const isAdmin = group.admin === user._id
  const { token } = user

  const save = async (request) => {
    setSaving(true)
    setError("")
    try {
      const updated = await request()
      if (updated) {
        dispatch(conversationUpserted(updated))
      } else {
        dispatch(getConversations(token))
      }
      return true
    } catch (err) {
      setError(errorMessage(err))
      return false
    } finally {
      setSaving(false)
    }
  }
  const addMembers = async () => {
    const ids = added.map((person) => person._id)
    if (await save(() => addGroupMembers(token, group._id, ids))) setAdded([])
  }
  const removeMember = (member) => {
    if (window.confirm(`Remove ${capitalize(member.name)} from the group?`)) {
      save(() => removeGroupMember(token, group._id, member._id))
    }
  }
  const leave = () => {
    if (window.confirm("Leave this group?")) {
      save(() => removeGroupMember(token, group._id, user._id))
    }
  }
  const changePicture = (e) => {
    const [file] = e.target.files
    e.target.value = ""
    if (!file) return
    if (file.size > 1024 * 1024 * 5) {
      setError(`${file.name} is too large, maximum 5mb allowed.`)
      return
    }
    save(() => changeGroupPicture(token, group._id, file))
  }

  return (
    <Modal title="Group info" onClose={onClose}>
      <div className="flex flex-col items-center gap-y-2">
        <img
          src={group.picture}
          alt=""
          className="w-24 h-24 rounded-full object-cover"
        />
        {isAdmin ? (
          <>
            <button
              type="button"
              className="text-sm text-green_1"
              disabled={saving}
              onClick={() => pictureRef.current.click()}
            >
              Change picture
            </button>
            <input
              type="file"
              hidden
              ref={pictureRef}
              accept="image/png,image/jpeg,image/webp"
              onChange={changePicture}
            />
          </>
        ) : (
          <p className="text-lg font-bold wrap-anywhere">{group.name}</p>
        )}
      </div>
      {isAdmin ? (
        <div className="flex gap-x-2">
          <input
            type="text"
            aria-label="Group name"
            maxLength={50}
            className="input min-w-0 px-3 py-2"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          <button
            type="button"
            className="shrink-0 px-4 rounded-lg bg-green_2 disabled:opacity-50"
            disabled={saving || !name.trim() || name.trim() === group.name}
            onClick={() => save(() => renameGroup(token, group._id, name))}
          >
            Save
          </button>
        </div>
      ) : null}
      {error ? (
        <p role="alert" className="text-sm text-red-400">
          {error}
        </p>
      ) : null}
      <div>
        <h3 className="text-sm dark:text-dark_text_2">
          {group.users.length} {group.users.length === 1 ? "member" : "members"}
        </h3>
        <ul>
          {group.users.map((member) => (
            <UserRow
              key={member._id}
              person={member}
              label={member._id === group.admin ? "Admin" : ""}
            >
              {isAdmin && member._id !== user._id ? (
                <button
                  type="button"
                  aria-label={`Remove ${member.name} from group`}
                  className="shrink-0 text-sm text-red-400"
                  disabled={saving}
                  onClick={() => removeMember(member)}
                >
                  Remove
                </button>
              ) : null}
            </UserRow>
          ))}
        </ul>
      </div>
      {isAdmin ? (
        <div className="space-y-2">
          <h3 className="text-sm dark:text-dark_text_2">Add members</h3>
          <UserPicker
            selected={added}
            setSelected={setAdded}
            excludedIds={group.users.map((member) => member._id)}
          />
          {added.length > 0 ? (
            <button
              type="button"
              className="w-full p-3 rounded-full font-semibold bg-green_1 disabled:opacity-50"
              disabled={saving}
              onClick={addMembers}
            >
              Add to group
            </button>
          ) : null}
        </div>
      ) : null}
      <button
        type="button"
        className="w-full p-3 rounded-full font-semibold text-red-400 border border-red-400"
        disabled={saving}
        onClick={leave}
      >
        Leave group
      </button>
    </Modal>
  )
}
