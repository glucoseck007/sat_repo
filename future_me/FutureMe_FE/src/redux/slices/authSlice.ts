import axios from "axios";
import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";

// Update the AuthState interface to match the response data
interface User {
  accountId: string;
  email: string;
  username: string;
  role: string;
  fullName: string;
}

interface AuthState {
  user: User | null;
  isLoading: boolean;
  error: string | null;
}

// Initialize state with user data from localStorage if it exists
const initialState: AuthState = {
  user: localStorage.getItem("user")
    ? JSON.parse(localStorage.getItem("user") as string)
    : null,
  isLoading: false,
  error: null,
};

export const login = createAsyncThunk(
  "auth/login",
  async (
    credentials: { email: string; password: string },
    { rejectWithValue }
  ) => {
    try {
      const response = await axios.post(
        `${import.meta.env.VITE_BACKEND_API}/auth/login`,
        credentials,
        {
          headers: {
            "Content-Type": "application/json",
            "x-one-time-uuid": "6b1eeb8d-8d2f-4e8c-92c8-5d2f5276d3a6",
            "x-event-time": "2024-11-18T01:53:59+00:00",
          },
          withCredentials: true,
        }
      );

      if (response.data.result === "OK") {
        return response.data.data;
      }
      return rejectWithValue("Login failed: Invalid response");
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data?.message || "An error occurred during login"
      );
    }
  }
);

export const logout = createAsyncThunk(
  "auth/logout",
  async (_, { rejectWithValue }) => {
    try {
      // Xóa toàn bộ localStorage
      localStorage.clear();

      // Xóa cookies
      document.cookie.split(";").forEach((cookie) => {
        const cookieName = cookie.split("=")[0].trim();
        document.cookie = `${cookieName}=;expires=${new Date(0).toUTCString()};path=/`;
      });

      return;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data?.message || "An error occurred during logout"
      );
    }
  }
);

export const googleLogin = createAsyncThunk(
  "auth/googleLogin",
  async (_, { rejectWithValue }) => {
    try {
      const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;
      const redirectUri = import.meta.env.VITE_GOOGLE_REDIRECT_URI;
      const scope = "email profile";
      const responseType = "code";

      const googleAuthUrl = `https://accounts.google.com/o/oauth2/v2/auth?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=${responseType}&scope=${scope}`;

      window.location.href = googleAuthUrl;
      // We don't return anything here as it redirects
    } catch (error: any) {
      return rejectWithValue(
        error?.message || "Failed to initiate Google login"
      );
    }
  }
);

export const handleGoogleCallback = createAsyncThunk(
  "auth/handleGoogleCallback",
  async (code: string, { rejectWithValue }) => {
    try {
      const response = await axios.post(
        `${import.meta.env.VITE_BACKEND_API}/auth/outbound/authentication`,
        null,
        {
          params: { code },
          withCredentials: true,
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      const userData = response.data.data;
      if (userData.result === "OK") {
        return userData.data;
      }
      return rejectWithValue("Google authentication failed: Invalid response");
    } catch (error: any) {
      return rejectWithValue(
        error?.response?.data?.message ||
          "An error occurred during Google login"
      );
    }
  }
);

const authSlice = createSlice({
  name: "auth",
  initialState,
  reducers: {
    clearAuthState: (state) => {
      state.user = null;
      state.error = null;
      state.isLoading = false;
    },
  },
  extraReducers: (builder) => {
    builder
      // Login cases
      .addCase(login.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(login.fulfilled, (state, action) => {
        state.isLoading = false;
        state.user = action.payload;
        state.error = null;
        // Save specific fields to localStorage
        const userData = {
          accountId: action.payload.accountId,
          email: action.payload.email,
          username: action.payload.username,
          role: action.payload.role,
          fullName: action.payload.fullName, // Include fullName for Header
        };
        localStorage.setItem("user", JSON.stringify(userData));
      })
      .addCase(login.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Logout cases
      .addCase(logout.fulfilled, (state) => {
        state.isLoading = false;
        state.user = null;
        // Clear user data from localStorage on logout
        localStorage.removeItem("user");
      })
      .addCase(logout.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Google Login cases
      .addCase(googleLogin.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(googleLogin.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      })
      // Google Callback cases
      .addCase(handleGoogleCallback.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(handleGoogleCallback.fulfilled, (state, action) => {
        state.isLoading = false;
        state.user = action.payload;
        // Save specific fields for Google login as well
        const userData = {
          accountId: action.payload.accountId,
          email: action.payload.email,
          username: action.payload.username,
          role: action.payload.role,
          fullName: action.payload.fullName, // Include fullName for Header
        };
        localStorage.setItem("user", JSON.stringify(userData));
      })
      .addCase(handleGoogleCallback.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.payload as string;
      });
  },
});


export const { clearAuthState } = authSlice.actions;
export default authSlice.reducer;