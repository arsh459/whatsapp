import {
  CameraIcon,
  ContactIcon,
  DocumentIcon,
  PhotoIcon,
  PollIcon,
  StickerIcon,
} from "../../../../../svg"
import DocumentAttachment from "./DocumentAttachment"
import PhotoAttachment from "./PhotoAttachment"

export default function Menu() {
  return (
    <ul className="absolute z-20 bottom-14 [@media(height<500px)]:flex w-max openEmojiAnimation">
      <li>
        <button type="button" className="rounded-full">
          <PollIcon />
        </button>
      </li>
      <li>
        <button type="button" className="bg-[#0eabf4] rounded-full">
          <ContactIcon />
        </button>
      </li>
      <DocumentAttachment />

      <li>
        <button type="button" className=" bg-[#d3396d] rounded-full">
          <CameraIcon />
        </button>
      </li>
      <li>
        <button type="button" className="rounded-full">
          <StickerIcon />
        </button>
      </li>
      <PhotoAttachment />
    </ul>
  )
}
