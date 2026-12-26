import { createSlice, createAsyncThunk } from "@reduxjs/toolkit"
import axios from "axios"
import { uploadPicture } from "../utils/upload"

const AUTH_ENDPOINT = `${import.meta.env.VITE_API_ENDPOINT}/auth`

const initialState = {
  status: "",
  error: "",
  user: {
    id: "",
    name: "",
    email: "",
    picture: "",
    status: "",
    token: "",
  },
}

export const registerUser = createAsyncThunk(
  "auth/register",
  async ({ picture, ...values }, { rejectWithValue }) => {
    try {
      const { data } = await axios.post(`${AUTH_ENDPOINT}/register`, values)
      if (picture) {
        data.user.picture = await uploadPicture(picture, data.user.token).catch(
          () => {
            alert("Your account is ready, but the picture could not be uploaded.")
            return data.user.picture
          }
        )
      }
      return data
    } catch (error) {
      return rejectWithValue(error.response.data.error.message)
    }
  }
)
export const loginUser = createAsyncThunk(
  "auth/login",
  async (values, { rejectWithValue }) => {
    try {
      const { data } = await axios.post(`${AUTH_ENDPOINT}/login`, {
        ...values,
      })
      return data
    } catch (error) {
      return rejectWithValue(error.response.data.error.message)
    }
  }
)

export const userSlice = createSlice({
  name: "user",
  initialState: initialState,
  reducers: {
    logout: (state) => {
      state.status = ""
      state.error = ""
      state.user = {
        id: "",
        name: "",
        email: "",
        picture: "",
        status: "",
        token: "",
      }
    },
    changeStatus: (state, action) => {
      state.status = action.payload
    },
  },
  extraReducers(builder) {
    builder
      .addCase(registerUser.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(registerUser.fulfilled, (state, action) => {
        state.status = "succeeded"
        state.user = action.payload.user
      })
      .addCase(registerUser.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
      .addCase(loginUser.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(loginUser.fulfilled, (state, action) => {
        state.status = "succeeded"
        state.user = action.payload.user
      })
      .addCase(loginUser.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
  },
})

export const { logout, changeStatus } = userSlice.actions
export default userSlice.reducer
