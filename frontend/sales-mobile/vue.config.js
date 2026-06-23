const path = require('path')

module.exports = {
  chainWebpack(config) {
    config.module
      .rule('uni-template-export-defaults')
      .resourceQuery(/type=template/)
      .enforce('post')
      .use('uni-template-export-defaults-loader')
      .loader(path.resolve(__dirname, 'build/uni-template-export-defaults-loader.js'))
  }
}
