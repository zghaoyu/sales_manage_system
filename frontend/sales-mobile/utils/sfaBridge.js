/**
 * 分销 SFA APP 嵌入 H5 适配层。
 *
 * Phase1 只读取约定查询参数，不主动调用外部 APP 能力。
 */
export function getSfaEntryContext() {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage && currentPage.options ? currentPage.options : {}

  return {
    source: options.source === 'sfa' ? 'SFA' : 'DIRECT',
    employeeNo: options.employee_no || options.employeeNo || '',
    sfaToken: options.sfa_token || options.sfaToken || ''
  }
}

/**
 * 判断是否从分销 SFA 容器进入。
 *
 * @returns {boolean} 是否 SFA 入口。
 */
export function isSfaEntry() {
  return getSfaEntryContext().source === 'SFA'
}
