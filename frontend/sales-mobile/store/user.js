import { getCurrentUser } from '../api/auth'
import { getCurrentUserCache, setCurrentUserCache } from '../utils/token'

const state = {
  currentUser: getCurrentUserCache() || {}
}

const mutations = {
  SET_CURRENT_USER(moduleState, user) {
    moduleState.currentUser = user || {}
    setCurrentUserCache(moduleState.currentUser)
  }
}

const actions = {
  async loadCurrentUser({ commit }) {
    const user = await getCurrentUser()
    const cachedUser = getCurrentUserCache() || {}
    const mergedUser = {
      ...cachedUser,
      ...user,
      roleCodes: cachedUser.roleCodes || user.roleCodes || user.roleList || []
    }
    commit('SET_CURRENT_USER', mergedUser)
    return mergedUser
  },
  setCurrentUser({ commit }, user) {
    commit('SET_CURRENT_USER', user)
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
