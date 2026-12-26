import { useDispatch, useSelector } from "react-redux"
import Add from "./Add"
import { CloseIcon, SendIcon } from "../../../../svg"
import { uploadFiles } from "../../../../utils/upload"
import { useState } from "react"
import {
  clearFiles,
  removeFileFromFiles,
  sendMessage,
} from "../../../../features/chatSlice"
import SocketContext from "../../../../context/SocketContext"
import { ClipLoader } from "react-spinners"

function HandleAndSend({ activeIndex, setActiveIndex, message, socket }) {
  const dispatch = useDispatch()
  const { files, activeConversation } = useSelector((state) => state.chat)
  const { user } = useSelector((state) => state.user)
  const { token } = user
  const [loading, setLoading] = useState(false)

  const [error, setError] = useState("")

  //send Message handler
  const sendMessageHandler = async (e) => {
    e.preventDefault()
    if (loading) return
    setLoading(true)
    setError("")
    try {
      const uploaded_files = await uploadFiles(files, token)
      const newMessage = await dispatch(
        sendMessage({
          token,
          message,
          convo_id: activeConversation._id,
          files: uploaded_files,
        })
      ).unwrap()
      socket.emit("send message", newMessage)
      dispatch(clearFiles())
    } catch (err) {
      console.error(err)
      setError("Could not send your files. Please try again.")
    } finally {
      setLoading(false)
    }
  }

  //handle Remove files
  function handleRemoveFile(index) {
    const updatedFiles = files.filter((_, i) => i !== index)
    const nextIndex = index < activeIndex ? activeIndex - 1 : activeIndex
    setActiveIndex(Math.max(0, Math.min(nextIndex, updatedFiles.length - 1)))
    dispatch(removeFileFromFiles(updatedFiles))
  }

  return (
    <div className="flex flex-wrap md:flex-nowrap w-[97%] items-center justify-between gap-x-3 mt-2 border-t dark:border-dark_border_2">
      <span role="alert" className="w-full md:w-auto md:max-w-[25%] mt-2 empty:mt-0 text-sm text-red-400">
        {error}
      </span>
      {/* list files */}
      <div className="min-w-0 flex-1 overflow-x-auto scrollbar">
        <div className="flex gap-x-2 w-max mx-auto">
          {files.map((file, i) => {
            return (
              <div
                key={i}
                className={`fileThumbnail shrink-0 relative w-14 h-14 border dark:border-white rounded-md overflow-hidden mt-2 cursor-pointer flex align-middle ${
                  activeIndex === i ? "border-[3px] border-green_1!" : ""
                }`}
                onClick={() => {
                  setActiveIndex(i)
                }}
              >
                {file.type === "IMAGE" ? (
                  <img
                    src={file.fileData}
                    alt=""
                    className="w-full h-full object-cover"
                  />
                ) : file.type === "VIDEO" ? (
                  <video
                    src={file.fileData}
                    muted
                    playsInline
                    preload="metadata"
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <img
                    src={`../../../../images/file/${file.type}.png`}
                    className="w-8 h-10 mt-1.5 ml-2.5"
                  />
                )}
                <div
                  className="removeFileIcon hidden absolute right-0 top-0 p-1"
                  onClick={(e) => {
                    e.stopPropagation()
                    handleRemoveFile(i)
                  }}
                >
                  <CloseIcon className="dark:fill-red-500 w-4 h-4" />
                </div>
              </div>
            )
          })}
          {/* add another file */}
          <Add setActiveIndex={setActiveIndex} />
        </div>
      </div>

      <div
        className="shrink-0 bg-green_1 w-14 h-14 mt-2 rounded-full flex items-center justify-center cursor-pointer"
        onClick={sendMessageHandler}
      >
        {loading ? (
          <ClipLoader color="#E9EDEF" size={25} />
        ) : (
          <SendIcon className="fill-white" />
        )}
      </div>
    </div>
  )
}
const HandleAndSendWithSocket = (props) => {
  return (
    <SocketContext.Consumer>
      {(socket) => <HandleAndSend {...props} socket={socket} />}
    </SocketContext.Consumer>
  )
}
export default HandleAndSendWithSocket
