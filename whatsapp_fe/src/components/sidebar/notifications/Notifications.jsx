import { useEffect, useState } from "react"
import { ArrowIcon, CloseIcon, NotificationIcon } from "../../../svg"
import {
  enableNotifications,
  notificationsSupported,
} from "../../../utils/notifications"

const DISMISSED_KEY = "notifications-banner-dismissed"

export default function Notifications() {
  const [dismissed, setDismissed] = useState(() =>
    Boolean(localStorage.getItem(DISMISSED_KEY))
  )
  const [permission, setPermission] = useState(() =>
    notificationsSupported() ? Notification.permission : "unsupported"
  )
  const blocked = permission === "denied"

  useEffect(() => {
    if (!notificationsSupported()) return
    const update = () => setPermission(Notification.permission)
    window.addEventListener("focus", update)
    return () => window.removeEventListener("focus", update)
  }, [])

  if (dismissed || !["default", "denied"].includes(permission)) return null

  const enable = async () => {
    setPermission(await enableNotifications())
  }
  const dismiss = () => {
    localStorage.setItem(DISMISSED_KEY, "true")
    setDismissed(true)
  }
  return (
    <div className="h-[90px] shrink-0 dark:bg-dark_bg_3 flex items-center justify-between p-[13px]">
      <button
        type="button"
        className="min-w-0 flex items-center gap-x-4 text-left"
        disabled={blocked}
        onClick={enable}
      >
        <span className="shrink-0">
          <NotificationIcon className="dark:fill-blue_1 " />
        </span>
        <span className="flex flex-col">
          <span className="textPrimary">
            {blocked
              ? "Notifications are blocked"
              : "Get notified of new messages"}
          </span>
          <span className="textSecondary mt-0.5 flex items-center gap-0.5">
            {blocked ? (
              "Allow them in your browser's site settings"
            ) : (
              <>
                Turn on notifications
                <ArrowIcon className="dark:fill-dark_svg_2 mt-1" />
              </>
            )}
          </span>
        </span>
      </button>
      <button
        type="button"
        aria-label="Dismiss"
        className="shrink-0"
        onClick={dismiss}
      >
        <CloseIcon className="dark:fill-dark_svg_2" />
      </button>
    </div>
  )
}
