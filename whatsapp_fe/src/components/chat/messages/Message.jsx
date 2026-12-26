import moment from "moment"
import { TraingleIcon } from "../../../svg"
export default function Message({ message, me }) {
  return (
    <div
      className={`w-full flex mt-2 space-x-3 max-w-[85%] sm:max-w-sm lg:max-w-md ${
        me ? "ml-auto justify-end" : ""
      }`}
    >
      <div className="min-w-0">
        <div
          className={`relative h-full dark:text-dark_text_1 p-2 rounded-lg ${
            me ? "bg-green_3" : "dark:bg-dark_bg_2"
          }`}
        >
          <p className="float-left h-full max-w-full text-sm pb-4 pr-8 wrap-anywhere">
            {message.message}
          </p>
          <span className="absolute right-1.5 bottom-1.5 leading-none  text-xs text-dark_text_5">
            {moment(message.createdAt).format("HH:mm")}
          </span>
          {!me ? (
            <span>
              <TraingleIcon className="dark:fill-dark_bg_2 rotate-[60deg] absolute top-[-5px] -left-1.5" />
            </span>
          ) : null}
        </div>
      </div>
    </div>
  )
}
