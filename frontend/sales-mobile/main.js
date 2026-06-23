import Vue from 'vue'
import App from './App'
import store from './store'
import MobileBackButton from './components/MobileBackButton.vue'
import OfficeManagerTabBar from './components/OfficeManagerTabBar.vue'
import DivisionDirectorTabBar from './components/DivisionDirectorTabBar.vue'

Vue.config.productionTip = false
Vue.component('MobileBackButton', MobileBackButton)
Vue.component('OfficeManagerTabBar', OfficeManagerTabBar)
Vue.component('DivisionDirectorTabBar', DivisionDirectorTabBar)
App.mpType = 'app'

const app = new Vue({
  store,
  ...App
})

app.$mount()
