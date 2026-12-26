import { messagePreview } from "./chat"

export const notificationsSupported = () =>
  "Notification" in window && "serviceWorker" in navigator

const showNotification = async (title, options) => {
  await navigator.serviceWorker.register("/sw.js")
  const registration = await navigator.serviceWorker.ready
  await registration.showNotification(title, {
    icon: "/logo192.png",
    ...options,
  })
}

export const enableNotifications = async () => {
  const permission = await Notification.requestPermission()
  if (permission === "granted") {
    showNotification("Notifications are on", {
      body: "You will see new messages here.",
    }).catch(console.error)
  }
  return permission
}

export const showMessageNotification = async (message) => {
  if (!notificationsSupported() || Notification.permission !== "granted") return
  const { conversation, sender } = message
  const text = messagePreview(message)
  await showNotification(
    conversation.isGroup ? conversation.name : sender.name,
    {
      body: conversation.isGroup ? `${sender.name}: ${text}` : text,
      tag: conversation._id,
      renotify: true,
      data: { conversationId: conversation._id },
    }
  )
}
