import { useState } from "react"
import { useDispatch, useSelector } from "react-redux"
import {
  conversationUpserted,
  setActiveConversation,
} from "../../features/chatSlice"
import { createGroup, errorMessage } from "../../utils/api"
import Modal from "./Modal"
import UserPicker from "./UserPicker"

export default function NewGroup({ onClose }) {
  const dispatch = useDispatch()
  const { user } = useSelector((state) => state.user)
  const [name, setName] = useState("")
  const [members, setMembers] = useState([])
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState("")

  const create = async () => {
    setSaving(true)
    setError("")
    try {
      const group = await createGroup(
        user.token,
        name,
        members.map((member) => member._id)
      )
      dispatch(conversationUpserted(group))
      dispatch(setActiveConversation(group))
      onClose()
    } catch (err) {
      setError(errorMessage(err))
      setSaving(false)
    }
  }
  return (
    <Modal title="New group" onClose={onClose}>
      <input
        autoFocus
        type="text"
        aria-label="Group name"
        placeholder="Group name"
        maxLength={50}
        className="input px-3 py-2"
        value={name}
        onChange={(e) => setName(e.target.value)}
      />
      <UserPicker selected={members} setSelected={setMembers} />
      {error ? <p className="text-sm text-red-400">{error}</p> : null}
      <button
        type="button"
        className="w-full p-3 rounded-full font-semibold bg-green_1 disabled:opacity-50"
        disabled={saving || !name.trim() || members.length === 0}
        onClick={create}
      >
        Create group
      </button>
    </Modal>
  )
}
