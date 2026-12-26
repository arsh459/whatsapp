self.addEventListener("notificationclick", (event) => {
  event.notification.close()
  const conversationId = event.notification.data?.conversationId
  event.waitUntil(
    self.clients.matchAll({ type: "window", includeUncontrolled: true }).then((windows) => {
      const [client] = windows
      if (!client) return self.clients.openWindow("/")
      client.postMessage({ conversationId })
      return client.focus()
    })
  )
})
