import { getPermissionSummary } from '../api/auth'
import { getPermissionSummaryCache, setPermissionSummaryCache } from '../utils/token'

const state = {
  summary: getPermissionSummaryCache() || {}
}

const mutations = {
  SET_PERMISSION_SUMMARY(moduleState, summary) {
    moduleState.summary = summary || {}
    setPermissionSummaryCache(moduleState.summary)
  }
}

const actions = {
  async loadPermissionSummary({ commit }) {
    const summary = await getPermissionSummary()
    commit('SET_PERMISSION_SUMMARY', summary)
    return summary
  },
  setPermissionSummary({ commit }, summary) {
    commit('SET_PERMISSION_SUMMARY', summary)
  }
}

const getters = {
  roleList(moduleState) {
    return moduleState.summary.roleList || []
  },
  dataScope(moduleState) {
    return moduleState.summary.dataScope || ''
  },
  apiPermissions(moduleState) {
    return moduleState.summary.apiPermissions || []
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}
