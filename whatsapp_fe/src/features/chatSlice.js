import { createAsyncThunk, createSlice } from "@reduxjs/toolkit"
import axios from "axios"
import { logout } from "./userSlice"
import { errorMessage, getMessagePage, markConversationRead } from "../utils/api"
import { showMessageNotification } from "../utils/notifications"
const CONVERSATION_ENDPOINT = `${import.meta.env.VITE_API_ENDPOINT}/conversation`
const MESSAGE_ENDPOINT = `${import.meta.env.VITE_API_ENDPOINT}/message`
const initialState = {
  status: "",
  error: "",
  conversations: [],
  activeConversation: {},
  messages: [],
  hasMoreMessages: false,
  loadingOlder: false,
  notifications: [],
  files: [],
  compose: null,
}

const latest = (first, second) =>
  !first || new Date(second) > new Date(first) ? second : first

const patchConversation = (state, id, patch) => {
  state.conversations.filter((c) => c._id === id).forEach(patch)
  if (state.activeConversation._id === id) patch(state.activeConversation)
}

const upsertConversation = (state, conversation) => {
  const index = state.conversations.findIndex((c) => c._id === conversation._id)
  if (index === -1) {
    state.conversations.unshift(conversation)
  } else {
    state.conversations[index] = conversation
  }
  if (state.activeConversation._id === conversation._id) {
    state.activeConversation = conversation
  }
}

const activate = (state, conversation) => {
  if (state.activeConversation._id !== conversation._id) {
    state.messages = []
    state.hasMoreMessages = false
    state.files = []
    state.compose = null
  }
  state.activeConversation = conversation
}

const isAfter = (first, second) =>
  new Date(first.createdAt) > new Date(second.createdAt)

const addMessage = (state, message) => {
  const { _id } = message.conversation
  if (
    state.activeConversation._id === _id &&
    !state.messages.some((m) => m._id === message._id)
  ) {
    const index = state.messages.findLastIndex((m) => !isAfter(m, message))
    state.messages.splice(index + 1, 0, message)
  }
  const index = state.conversations.findIndex((c) => c._id === _id)
  if (index === -1) return
  const { latestMessage } = state.conversations[index]
  if (!latestMessage || isAfter(message, latestMessage)) {
    const [conversation] = state.conversations.splice(index, 1)
    conversation.latestMessage = message
    state.conversations.unshift(conversation)
  }
}

const mergeLatestPage = (state, { messages, hasMore }) => {
  const known = state.messages
  const pageIds = new Set(messages.map((m) => m._id))
  const [first] = messages
  const last = messages[messages.length - 1]
  const overlaps = known.some((m) => pageIds.has(m._id))
  const older = overlaps
    ? known.filter((m) => !pageIds.has(m._id) && isAfter(first, m))
    : []
  const newer = last
    ? known.filter((m) => !pageIds.has(m._id) && isAfter(m, last))
    : known
  if (older.length === 0) state.hasMoreMessages = hasMore
  state.messages = [...older, ...messages, ...newer]
}

export const getConversations = createAsyncThunk(
  "conversation/all",
  async (token, { rejectWithValue }) => {
    try {
      const { data } = await axios.get(`${CONVERSATION_ENDPOINT}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
      return data
    } catch (error) {
      return rejectWithValue(errorMessage(error))
    }
  }
)
export const open_create_conversation = createAsyncThunk(
  "conversation/open_create",
  async (values, { rejectWithValue }) => {
    const { token, receiver_id } = values
    try {
      const { data } = await axios.post(
        `${CONVERSATION_ENDPOINT}`,
        { receiver_id },
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      )
      return data
    } catch (error) {
      return rejectWithValue(errorMessage(error))
    }
  }
)
export const getConversationMessages = createAsyncThunk(
  "conversation/messages",
  async (values, { rejectWithValue }) => {
    const { token, convo_id } = values
    try {
      const { data } = await axios.get(`${MESSAGE_ENDPOINT}/${convo_id}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
      return data
    } catch (error) {
      return rejectWithValue(errorMessage(error))
    }
  }
)
export const getOlderMessages = createAsyncThunk(
  "conversation/olderMessages",
  async ({ limit }, { getState }) => {
    const { user, chat } = getState()
    return getMessagePage(
      user.user.token,
      chat.activeConversation._id,
      chat.messages[0]._id,
      limit
    )
  },
  {
    condition: (_, { getState }) => {
      const { hasMoreMessages, loadingOlder } = getState().chat
      return hasMoreMessages && !loadingOlder
    },
  }
)

export const loadUntilMessage = (id) => async (dispatch, getState) => {
  const conversationId = getState().chat.activeConversation._id
  const isMissing = () => {
    const { activeConversation, messages, hasMoreMessages } = getState().chat
    return (
      activeConversation._id === conversationId &&
      hasMoreMessages &&
      !messages.some((m) => m._id === id)
    )
  }
  while (isMissing()) {
    if (getState().chat.loadingOlder) {
      await new Promise((resolve) => setTimeout(resolve, 50))
    } else {
      await dispatch(getOlderMessages({ limit: 100 })).unwrap()
    }
  }
}

export const sendMessage = createAsyncThunk(
  "message/send",
  async (values, { rejectWithValue }) => {
    const { token, message, convo_id, files, reply_to } = values
    try {
      const { data } = await axios.post(
        `${MESSAGE_ENDPOINT}`,
        { message, convo_id, files, reply_to },
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      )
      return data
    } catch (error) {
      return rejectWithValue(errorMessage(error))
    }
  }
)
export const markRead = createAsyncThunk(
  "conversation/read",
  ({ token, convo_id }) => markConversationRead(token, convo_id)
)

export const refreshChat = () => (dispatch, getState) => {
  const { user, chat } = getState()
  const { token } = user.user
  dispatch(getConversations(token))
  if (chat.activeConversation._id) {
    dispatch(
      getConversationMessages({ token, convo_id: chat.activeConversation._id })
    )
  }
}

const receivedIds = new Set()

export const receiveMessage = (message) => (dispatch, getState) => {
  if (receivedIds.has(message._id)) return
  receivedIds.add(message._id)
  const { user, chat } = getState()
  const { _id } = message.conversation
  const conversation = chat.conversations.find((c) => c._id === _id)
  const { latestMessage } = conversation || {}
  if (conversation && (!latestMessage || isAfter(message, latestMessage))) {
    dispatch(messageReceived(message))
  } else {
    dispatch(messageRecovered(message))
    dispatch(getConversations(user.user.token))
  }
  if (!document.hasFocus() || chat.activeConversation._id !== _id) {
    showMessageNotification(message).catch(console.error)
  }
}

export const chatSlice = createSlice({
  name: "chat",
  initialState,
  reducers: {
    setActiveConversation: (state, action) => {
      activate(state, action.payload)
    },
    closeConversation: (state) => {
      activate(state, {})
    },
    conversationUpserted: (state, action) => {
      upsertConversation(state, action.payload)
    },
    messageRecovered: (state, action) => {
      addMessage(state, action.payload)
    },
    messageReceived: (state, action) => {
      addMessage(state, action.payload)
      patchConversation(state, action.payload.conversation._id, (c) => {
        c.unread = (c.unread || 0) + 1
      })
    },
    messageUpdated: (state, action) => {
      const updated = action.payload
      state.messages = state.messages.map((message) => {
        if (message._id === updated._id) {
          return { ...updated, conversation: message.conversation }
        }
        if (message.replyTo?._id === updated._id) {
          return {
            ...message,
            replyTo: {
              ...message.replyTo,
              message: updated.message,
              fileCount: updated.files.length,
              deleted: updated.deleted,
            },
          }
        }
        return message
      })
      patchConversation(state, updated.conversation, (c) => {
        if (c.latestMessage?._id === updated._id) c.latestMessage = updated
      })
      if (updated.deleted && state.compose?.message._id === updated._id) {
        state.compose = null
      }
    },
    receiptUpdated: (state, action) => {
      const { conversation, user, deliveredAt, readAt, isMine } = action.payload
      patchConversation(state, conversation, (c) => {
        const member = c.users.find((u) => u._id === user)
        if (!member) return
        if (deliveredAt) {
          member.deliveredAt = latest(member.deliveredAt, deliveredAt)
        }
        if (readAt) {
          member.readAt = latest(member.readAt, readAt)
          if (isMine) c.unread = 0
        }
      })
    },
    usersWentOffline: (state, action) => {
      const { ids, at } = action.payload
      const update = (member) => {
        if (ids.includes(member._id)) member.lastSeenAt = at
      }
      state.conversations.forEach((c) => c.users.forEach(update))
      state.activeConversation.users?.forEach(update)
    },
    setCompose: (state, action) => {
      state.compose = action.payload
    },
    addFiles: (state, action) => {
      state.files = [...state.files, action.payload]
    },
    clearFiles: (state, action) => {
      state.files = []
    },
    removeFileFromFiles: (state, action) => {
      state.files = action.payload
    },
  },
  extraReducers(builder) {
    builder
      .addCase(getConversations.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(getConversations.fulfilled, (state, action) => {
        state.status = "succeeded"
        state.conversations = action.payload
        const active = action.payload.find(
          (c) => c._id === state.activeConversation._id
        )
        if (active) {
          state.activeConversation = active
        } else if (state.activeConversation.isGroup) {
          activate(state, {})
        }
      })
      .addCase(getConversations.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
      .addCase(open_create_conversation.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(open_create_conversation.fulfilled, (state, action) => {
        state.status = "succeeded"
        activate(state, action.payload)
        upsertConversation(state, action.payload)
      })
      .addCase(open_create_conversation.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
      .addCase(getConversationMessages.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(getConversationMessages.fulfilled, (state, action) => {
        state.status = "succeeded"
        if (state.activeConversation._id === action.meta.arg.convo_id) {
          mergeLatestPage(state, action.payload)
        }
      })
      .addCase(getOlderMessages.pending, (state) => {
        state.loadingOlder = true
      })
      .addCase(getOlderMessages.fulfilled, (state, action) => {
        state.loadingOlder = false
        const { conversationId, messages, hasMore } = action.payload
        if (state.activeConversation._id !== conversationId) return
        const known = new Set(state.messages.map((m) => m._id))
        state.messages.unshift(...messages.filter((m) => !known.has(m._id)))
        state.hasMoreMessages = hasMore
      })
      .addCase(getOlderMessages.rejected, (state) => {
        state.loadingOlder = false
      })
      .addCase(getConversationMessages.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
      .addCase(sendMessage.pending, (state, action) => {
        state.status = "loading"
      })
      .addCase(sendMessage.fulfilled, (state, action) => {
        state.status = "succeeded"
        addMessage(state, action.payload)
      })
      .addCase(markRead.pending, (state, action) => {
        patchConversation(state, action.meta.arg.convo_id, (c) => {
          c.unread = 0
        })
      })
      .addCase(logout, () => initialState)
      .addCase(sendMessage.rejected, (state, action) => {
        state.status = "failed"
        state.error = action.payload
      })
  },
})
export const {
  messageReceived,
  messageRecovered,
  setActiveConversation,
  closeConversation,
  conversationUpserted,
  messageUpdated,
  receiptUpdated,
  usersWentOffline,
  setCompose,
  addFiles,
  clearFiles,
  removeFileFromFiles,
} = chatSlice.actions
export default chatSlice.reducer
