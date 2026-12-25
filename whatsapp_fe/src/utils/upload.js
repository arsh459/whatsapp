import axios from "axios"

const cloud_secret = import.meta.env.VITE_CLOUD_SECRET
const cloud_name = import.meta.env.VITE_CLOUD_NAME

export const uploadFiles = async (files) => {
  let uploaded = []
  for (const { file, type } of files) {
    uploaded.push({ file: await uploadToCloudinary(file), type })
  }
  return uploaded
}

const uploadToCloudinary = async (file) => {
  const formData = new FormData()
  formData.append("upload_preset", cloud_secret)
  formData.append("file", file)
  const { data } = await axios.post(
    `https://api.cloudinary.com/v1_1/${cloud_name}/raw/upload`,
    formData
  )
  return data
}
