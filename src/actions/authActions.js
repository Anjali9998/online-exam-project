import * as authConstants from "../constants/authConstants";
import authServices from "../services/authServices";

// =========================
// REGISTER ACTION
// =========================
export const register = async (dispatch, user) => {
  dispatch({ type: authConstants.USER_REGISTER_REQUEST });

  try {
    const response = await authServices.register(user);

    if (response && response.isRegistered) {
      return dispatch({
        type: authConstants.USER_REGISTER_SUCCESS,
        payload: response.isRegistered,
      });
    }

    return dispatch({
      type: authConstants.USER_REGISTER_FAILURE,
      payload: response.error || "Registration failed",
    });
  } catch (error) {
    return dispatch({
      type: authConstants.USER_REGISTER_FAILURE,
      payload: error.response?.data || "Registration failed",
    });
  }
};

// =========================
// LOGIN ACTION
// =========================
export const login = async (dispatch, username, password) => {
  dispatch({ type: authConstants.USER_LOGIN_REQUEST });

  try {
    const data = await authServices.login(username, password);

    if (data && data.user) {
      return dispatch({
        type: authConstants.USER_LOGIN_SUCCESS,
        payload: data.user,
      });
    }

    return dispatch({
      type: authConstants.USER_LOGIN_FAILURE,
      payload: data || "Login failed",
    });
  } catch (error) {
    return dispatch({
      type: authConstants.USER_LOGIN_FAILURE,
      payload: error.response?.data || "Login failed",
    });
  }
};

// =========================
// LOGOUT ACTION (IMPORTANT)
// =========================
export const logout = (dispatch) => {
  // ✅ Clear local storage
  localStorage.removeItem("user");
  localStorage.removeItem("jwtToken");

  // ✅ Reset redux state
  dispatch({
    type: authConstants.USER_LOGOUT,
  });
};