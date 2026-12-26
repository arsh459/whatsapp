import axios from "axios"

const FILES_ENDPOINT = `${import.meta.env.VITE_API_ENDPOINT}/files`
const PICTURE_ENDPOINT = `${import.meta.env.VITE_API_ENDPOINT}/user/picture`

export const uploadFiles = async (files, token) => {
  let uploaded = []
  for (const { file, type } of files) {
    const { data } = await axios.postForm(
      FILES_ENDPOINT,
      { file },
      { headers: { Authorization: `Bearer ${token}` } }
    )
    uploaded.push({ file: data, type })
  }
  return uploaded
}

export const uploadPicture = async (file, token) => {
  const { data } = await axios.putForm(
    PICTURE_ENDPOINT,
    { file },
    { headers: { Authorization: `Bearer ${token}` } }
  )
  return data.picture
}
