module.exports = function uniTemplateExportDefaultsLoader(source) {
  const additions = []

  if (!/\bvar\s+recyclableRender\b/.test(source) && !/\blet\s+recyclableRender\b/.test(source) && !/\bconst\s+recyclableRender\b/.test(source)) {
    additions.push('var recyclableRender;')
  }

  if (!/\bvar\s+components\b/.test(source) && !/\blet\s+components\b/.test(source) && !/\bconst\s+components\b/.test(source)) {
    additions.push('var components;')
  }

  if (additions.length === 0) {
    return source
  }

  return `${additions.join('\n')}\n${source}`
}
