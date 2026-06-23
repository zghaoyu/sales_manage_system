<script>
/**
 * UniApp 根组件。
 *
 * WHY: 飞书 H5、分销 APP 嵌入 H5 和浏览器调试共用同一套入口，
 * 因此全局只做样式和运行态初始化，不在根组件里绑定具体角色业务。
 */
export default {
  onLaunch() {
    if (typeof uni.onTabBarMidButtonTap === 'function') {
      uni.onTabBarMidButtonTap(this.showCreateActions)
    }
  },
  methods: {
    showCreateActions() {
      uni.showActionSheet({
        itemList: ['填写工作计划', '填写工作结果', '填写日报'],
        success: ({ tapIndex }) => {
          if (tapIndex === 0) {
            uni.switchTab({ url: '/pages/sales-director/plans/index' })
            return
          }
          if (tapIndex === 1) {
            uni.navigateTo({ url: '/pages/sales-director/results/index' })
            return
          }
          uni.switchTab({ url: '/pages/sales-director/report/index' })
        }
      })
    }
  }
}
</script>

<style>
/* #ifdef H5 */
@import './node_modules/@dcloudio/uni-h5/dist/index.css';
/* #endif */
@import './common/styles.css';
</style>
