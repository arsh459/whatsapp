import moment from "moment"
import { capitalize } from "./string"

export const getOtherMember = (user, conversation) =>
  conversation.users.find((member) => member._id !== user._id)

export const getConversationName = (user, conversation) =>
  conversation.isGroup
    ? conversation.name
    : capitalize(getOtherMember(user, conversation).name)

export const getConversationPicture = (user, conversation) =>
  conversation.isGroup
    ? conversation.picture
    : getOtherMember(user, conversation).picture

export const checkOnlineStatus = (onlineUsers, user, conversation) => {
  if (conversation.isGroup) return false
  const other = getOtherMember(user, conversation)
  return onlineUsers.some((online) => online.userId === other._id)
}

export const messagePreview = (message) => {
  if (message.deleted) return "This message was deleted"
  if (message.message) return message.message
  const count = message.files?.length ?? message.fileCount ?? 0
  if (count === 0) return ""
  return count === 1 ? "📎 File" : `📎 ${count} files`
}

export const getMessageStatus = (message, conversation, userId) => {
  const sentAt = new Date(message.createdAt)
  const others = conversation.users.filter((member) => member._id !== userId)
  const allReached = (field) =>
    others.length > 0 &&
    others.every((member) => member[field] && new Date(member[field]) >= sentAt)
  if (allReached("readAt")) return "read"
  if (allReached("deliveredAt")) return "delivered"
  return "sent"
}

export const formatLastSeen = (date) =>
  date
    ? `last seen ${moment(date).calendar(null, {
        sameDay: "[today at] HH:mm",
        lastDay: "[yesterday at] HH:mm",
        lastWeek: "dddd [at] HH:mm",
        sameElse: "DD/MM/YYYY",
      })}`
    : ""
