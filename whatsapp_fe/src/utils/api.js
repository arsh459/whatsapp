import axios from "axios"

const CONVERSATION = "/conversation"
const MESSAGE = "/message"

const request = async (token, method, path, data) => {
  const response = await axios({
    method,
    url: `${import.meta.env.VITE_API_ENDPOINT}${path}`,
    data,
    headers: { Authorization: `Bearer ${token}` },
  })
  return response.data
}

export const errorMessage = (error) =>
  error.response?.data?.error?.message ||
  "Something went wrong. Please try again."

export const searchUsers = (token, search) =>
  request(token, "get", `/user?search=${encodeURIComponent(search)}`)

export const createGroup = (token, name, users) =>
  request(token, "post", `${CONVERSATION}/group`, { name, users })

export const renameGroup = (token, id, name) =>
  request(token, "put", `${CONVERSATION}/${id}`, { name })

export const changeGroupPicture = (token, id, file) => {
  const form = new FormData()
  form.append("file", file)
  return request(token, "put", `${CONVERSATION}/${id}/picture`, form)
}

export const addGroupMembers = (token, id, users) =>
  request(token, "post", `${CONVERSATION}/${id}/members`, { users })

export const removeGroupMember = (token, id, userId) =>
  request(token, "delete", `${CONVERSATION}/${id}/members/${userId}`)

export const markConversationRead = (token, id) =>
  request(token, "post", `${CONVERSATION}/${id}/read`)

export const getMessagePage = async (token, id, before, limit) => ({
  conversationId: id,
  ...(await request(
    token,
    "get",
    `${MESSAGE}/${id}?before=${before}&limit=${limit}`
  )),
})

export const searchMessages = (token, id, keyword) =>
  request(
    token,
    "get",
    `${MESSAGE}/${id}/search?keyword=${encodeURIComponent(keyword)}`
  )

export const editMessage = (token, id, message) =>
  request(token, "put", `${MESSAGE}/${id}`, { message })

export const deleteMessage = (token, id) =>
  request(token, "delete", `${MESSAGE}/${id}`)

export const reactToMessage = (token, id, emoji) =>
  request(token, "put", `${MESSAGE}/${id}/reaction`, { emoji })
