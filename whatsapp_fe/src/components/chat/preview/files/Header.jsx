import { useDispatch, useSelector } from "react-redux"
import { CloseIcon } from "../../../../svg"
import { clearFiles } from "../../../../features/chatSlice"

export default function Header({ activeIndex }) {
  const dispatch = useDispatch()
  const clearFilesHandler = () => {
    dispatch(clearFiles())
  }
  const { files } = useSelector((state) => state.chat)

  return (
    <div className="w-full ">
      <div className="w-full flex items-center justify-between gap-x-6 pr-4">
        {/* Close Icon/ empy files */}
        <div
          className="shrink-0 translate-x-4 cursor-pointer"
          onClick={() => {
            clearFilesHandler()
          }}
        >
          <CloseIcon className="dark:fill-dark_svg_1" />
        </div>
        {/* File name */}
        <h1 className="dark:text-dark_text_1 text-[15px] truncate">
          {files[activeIndex]?.file?.name}
        </h1>
        {/* Empty tag */}
        <span></span>
      </div>
    </div>
  )
}
