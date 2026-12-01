/**
 * 限制图片组使用可访问的 HTTP 地址或站内绝对路径。
 */
export function isGalleryImageUrl(value) {
    if (typeof value !== 'string' || !/^(https?:\/\/|\/(?!\/))/i.test(value)) return false
    try {
        const url = new URL(value, 'https://terminal.invalid')
        return ['http:', 'https:'].includes(url.protocol) && !url.username && !url.password
    } catch {
        return false
    }
}

/**
 * 转义图片地址和替代文字，避免正文 HTML 属性被用户输入截断。
 */
function escapeAttribute(value) {
    return String(value).replace(/[&<>"']/g, (character) => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[character])
}

/**
 * 生成可在正文中补充地址的图片单元格，并转义地址和替代文字。
 */
function createGalleryImageCell(url, name) {
    return `<td><img src="${escapeAttribute(url)}" alt="${escapeAttribute(name || '图片')}" loading="lazy" /></td>`
}

/**
 * 将已校验的排版行统一保存为带列数标记的正文表格。
 */
function createGalleryTable(rows, columns) {
    return '\n\n' + `<table class="terminal-image-gallery terminal-image-gallery--${columns}"`
            + ` data-columns="${columns}" role="presentation">\n<tbody>\n${rows.join('\n')}\n</tbody>\n</table>\n\n`
}

/**
 * 将有序图片保存为正文表格，未选图片时生成一行可补充地址的占位单元格。
 */
export function createMarkdownGallery(images, columns) {
    if (![2, 3, 4].includes(columns)) return ''
    if (images.some((image) => !isGalleryImageUrl(image.url))) return ''
    const rows = []
    if (!images.length) {
        const cells = Array.from({ length: columns }, () => createGalleryImageCell('', '图片'))
        rows.push(`<tr>\n${cells.join('\n')}\n</tr>`)
    }
    for (let offset = 0; offset < images.length; offset += columns) {
        const cells = images.slice(offset, offset + columns)
            .map((image) => createGalleryImageCell(image.url, image.name))
        while (cells.length < columns) cells.push('<td></td>')
        rows.push(`<tr>\n${cells.join('\n')}\n</tr>`)
    }
    return createGalleryTable(rows, columns)
}

/**
 * 还原生成图片组时使用的属性转义，供地址校验和重新生成安全 HTML 使用。
 */
function decodeAttribute(value) {
    return value.replace(/&(amp|lt|gt|quot|#39);/g, (_, entity) => ({
        amp: '&', lt: '<', gt: '>', quot: '"', '#39': "'"
    })[entity])
}

/**
 * 仅接受图片组约定的表格、单元格和图片属性，拒绝夹带的标签、事件和非法地址。
 */
function parseGalleryTable(source) {
    const tablePattern = new RegExp('^<table\\s+class="terminal-image-gallery\\s+terminal-image-gallery--([234])"'
            + '\\s+data-columns="\\1"\\s+role="presentation"\\s*>\\s*<tbody>([\\s\\S]*?)</tbody>\\s*</table>$')
    const table = source.trim().match(tablePattern)
    if (!table) return ''
    const rowPattern = /<tr>\s*([\s\S]*?)<\/tr>/g
    const cellPattern = /<td>\s*(?:<img\s+src="([^"]*)"\s+alt="([^"]*)"\s+loading="lazy"\s*\/?>)?\s*<\/td>/g
    if (table[2].replace(rowPattern, '').trim()) return ''
    const columns = Number(table[1])
    const rows = []
    for (const row of table[2].matchAll(rowPattern)) {
        if (row[1].replace(cellPattern, '').trim()) return ''
        const cells = [...row[1].matchAll(cellPattern)]
        if (!cells.length || cells.length > columns) return ''
        const normalizedCells = []
        for (const cell of cells) {
            if (cell[1] !== undefined) {
                const url = decodeAttribute(cell[1])
                if (url !== '' && !isGalleryImageUrl(url)) return ''
                normalizedCells.push(createGalleryImageCell(url, decodeAttribute(cell[2])))
            } else {
                normalizedCells.push('<td></td>')
            }
        }
        while (normalizedCells.length < columns) normalizedCells.push('<td></td>')
        rows.push(`<tr>\n${normalizedCells.join('\n')}\n</tr>`)
    }
    if (!rows.length) return ''
    return createGalleryTable(rows, columns).trim() + '\n'
}

/**
 * 在保留编辑器原始 HTML 禁用策略的前提下，为所有编辑和阅读预览注册图片组块解析。
 */
export function markdownGalleryPlugin(markdown) {
    markdown.block.ruler.before('html_block', 'terminal_image_gallery', (state, startLine, endLine, silent) => {
        if (state.sCount[startLine] - state.blkIndent >= 4) return false
        const start = state.bMarks[startLine] + state.tShift[startLine]
        if (!/^<table(?:\s|$)/.test(state.src.slice(start, state.eMarks[startLine]))) {
            return false
        }
        let closingLine = startLine + 1
        while (closingLine < endLine) {
            const line = state.src.slice(state.bMarks[closingLine], state.eMarks[closingLine]).trim()
            if (line === '</table>') break
            closingLine++
        }
        if (closingLine === endLine) return false
        const source = state.getLines(startLine, closingLine + 1, state.blkIndent, false)
        const content = parseGalleryTable(source)
        if (!content.trim()) return false
        if (silent) return true
        const token = state.push('terminal_image_gallery', '', 0)
        token.block = true
        token.content = content
        token.map = [startLine, closingLine + 1]
        state.line = closingLine + 1
        return true
    }, { alt: ['paragraph', 'reference'] })
    markdown.renderer.rules.terminal_image_gallery = (tokens, index) => tokens[index].content
}
