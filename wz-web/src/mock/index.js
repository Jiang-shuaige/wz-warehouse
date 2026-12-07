/**
 * 内置 Mock 数据服务
 * ------------------------------------------------------------
 * 当环境变量 VITE_USE_MOCK=true 时，request.js 会用本模块接管所有 /api 请求，
 * 无需启动 Spring Boot + MySQL 即可完整体验登录、物资、入库、出库、统计报表。
 *
 * 数据说明：
 *  - 内置近 8 个月的出入库流水，按当前日期动态生成，保证图表始终有数据
 *  - 数据保存在内存中，刷新页面后恢复初始状态
 *  - 演示账号：admin / admin123（管理员）、operator / oper123（操作员）
 */

const DAY = 24 * 60 * 60 * 1000
const now = new Date()

function pad(n) {
  return String(n).padStart(2, '0')
}

function fmt(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function dateOnly(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function monthKey(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}`
}

/** 可复现的伪随机数，保证每次打开数据一致 */
function mulberry32(seed) {
  return function () {
    seed |= 0
    seed = (seed + 0x6d2b79f5) | 0
    let t = Math.imul(seed ^ (seed >>> 15), 1 | seed)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
}
const rand = mulberry32(20260601)

// ============================================================
// 基础数据
// ============================================================

const seedMaterials = [
  { code: 'WZ001', name: '六角螺丝钉', specs: 'M6*16 304不锈钢', unit: '袋', category: '五金件', stock: 100, minStock: 20, description: '每袋100颗，国标304不锈钢材质' },
  { code: 'WZ002', name: '绝缘胶带', specs: '宽20mm*长10m', unit: '卷', category: '电气材料', stock: 50, minStock: 10, description: '3M品牌黑色PVC绝缘胶带' },
  { code: 'WZ003', name: '安全帽', specs: 'ABS材质 红色', unit: '顶', category: '劳保用品', stock: 4, minStock: 10, description: '符合GB2811-2019标准' },
  { code: 'WZ004', name: 'A4打印纸', specs: '70g 500张/包', unit: '包', category: '办公用品', stock: 200, minStock: 50, description: '得力品牌A4复印纸' },
  { code: 'WZ005', name: '铜芯电缆线', specs: 'BV 2.5mm² 红色', unit: '卷', category: '电气材料', stock: 8, minStock: 15, description: '国标纯铜电线，每卷100米' },
  { code: 'WZ006', name: '活动扳手', specs: '12寸 铬钒钢', unit: '把', category: '工具', stock: 25, minStock: 5, description: '工业级活动扳手' },
  { code: 'WZ007', name: '棉纱手套', specs: '防滑耐磨 均码', unit: '双', category: '劳保用品', stock: 12, minStock: 30, description: '加厚棉纱劳保手套' },
  { code: 'WZ008', name: '防护眼镜', specs: '防飞溅 透明', unit: '副', category: '劳保用品', stock: 60, minStock: 15, description: 'PC镜片防冲击护目镜' },
  { code: 'WZ009', name: '油漆刷', specs: '3寸 猪毛', unit: '把', category: '五金件', stock: 40, minStock: 10, description: '木质手柄油漆刷' },
  { code: 'WZ010', name: '不锈钢焊条', specs: 'Φ3.2mm', unit: '公斤', category: '化工材料', stock: 18, minStock: 10, description: 'A102不锈钢焊条' },
  { code: 'WZ011', name: '工业酒精', specs: '99.7% 500ml', unit: '瓶', category: '化工材料', stock: 0, minStock: 5, description: '分析纯工业酒精' },
  { code: 'WZ012', name: '档案盒', specs: 'A4 55mm 蓝色', unit: '个', category: '办公用品', stock: 90, minStock: 20, description: 'PP材质加厚档案盒' }
]

const departments = ['生产车间', '设备维修部', '安全环保部', '行政办公室', '质检中心']
const recipients = ['张伟', '李娜', '王强', '刘洋', '陈静', '赵磊']
const suppliers = ['华东物资供应站', '恒信电气有限公司', '安达劳保用品厂', '晨光办公直营', '联合化工原料']
const operators = ['系统管理员', '仓库管理员']

const users = [
  { id: 1, username: 'admin', password: 'admin123', realName: '系统管理员', role: 'admin', phone: '13800000001', email: 'admin@wz.com', status: 1, createdAt: '2026-01-01 09:00:00' },
  { id: 2, username: 'operator', password: 'oper123', realName: '仓库管理员', role: 'operator', phone: '13800000002', email: 'oper@wz.com', status: 1, createdAt: '2026-01-01 09:00:00' },
  { id: 3, username: 'zhangsan', password: '123456', realName: '张三', role: 'operator', phone: '13800000003', email: 'zhangsan@wz.com', status: 1, createdAt: '2026-03-15 10:30:00' },
  { id: 4, username: 'lisi', password: '123456', realName: '李四', role: 'operator', phone: '13800000004', email: 'lisi@wz.com', status: 1, createdAt: '2026-04-02 14:20:00' }
]

const materials = seedMaterials.map((m, index) => {
  const created = new Date(now.getTime() - (seedMaterials.length - index) * 3 * DAY)
  return {
    id: index + 1,
    ...m,
    photo: '',
    createdAt: fmt(created),
    updatedAt: fmt(created)
  }
})

// ============================================================
// 生成近 8 个月的出入库流水
// ============================================================

let recordId = 1
const inboundRecords = []
const outboundRecords = []

for (let offset = 11; offset >= 0; offset--) {
  const base = new Date(now.getFullYear(), now.getMonth() - offset, 1)
  const daysInMonth = new Date(base.getFullYear(), base.getMonth() + 1, 0).getDate()
  const count = 10 + Math.floor(rand() * 7)

  for (let i = 0; i < count; i++) {
    const material = materials[Math.floor(rand() * materials.length)]
    const day = 1 + Math.floor(rand() * daysInMonth)
    const date = new Date(
      base.getFullYear(),
      base.getMonth(),
      day,
      8 + Math.floor(rand() * 9),
      Math.floor(rand() * 60)
    )
    if (date > now) continue

    if (rand() > 0.5) {
      inboundRecords.push({
        id: recordId++,
        materialId: material.id,
        materialCode: material.code,
        materialName: material.name,
        quantity: (1 + Math.floor(rand() * 8)) * 5,
        supplier: suppliers[Math.floor(rand() * suppliers.length)],
        operator: operators[Math.floor(rand() * operators.length)],
        remark: '',
        createdAt: fmt(date)
      })
    } else {
      outboundRecords.push({
        id: recordId++,
        materialId: material.id,
        materialCode: material.code,
        materialName: material.name,
        quantity: (1 + Math.floor(rand() * 4)) * 2,
        department: departments[Math.floor(rand() * departments.length)],
        recipient: recipients[Math.floor(rand() * recipients.length)],
        operator: operators[Math.floor(rand() * operators.length)],
        remark: '',
        createdAt: fmt(date)
      })
    }
  }
}

// 补齐最近 6 天的流水，保证工作台趋势图连续、可读
for (let offset = 6; offset >= 1; offset--) {
  const date = new Date(now.getFullYear(), now.getMonth(), now.getDate() - offset)
  const inMaterial = materials[(offset * 3) % materials.length]
  const outMaterial = materials[(offset * 5 + 2) % materials.length]

  inboundRecords.push({
    id: recordId++,
    materialId: inMaterial.id,
    materialCode: inMaterial.code,
    materialName: inMaterial.name,
    quantity: 10 + offset * 4,
    supplier: suppliers[offset % suppliers.length],
    operator: operators[offset % operators.length],
    remark: '',
    createdAt: fmt(new Date(date.getFullYear(), date.getMonth(), date.getDate(), 9, 20, 0))
  })

  outboundRecords.push({
    id: recordId++,
    materialId: outMaterial.id,
    materialCode: outMaterial.code,
    materialName: outMaterial.name,
    quantity: 3 + offset,
    department: departments[offset % departments.length],
    recipient: recipients[offset % recipients.length],
    operator: operators[offset % operators.length],
    remark: '',
    createdAt: fmt(new Date(date.getFullYear(), date.getMonth(), date.getDate(), 15, 40, 0))
  })
}

// 保证“今日入库/今日出库”不为 0，便于工作台展示
function todayAt(hour, minute) {
  return fmt(new Date(now.getFullYear(), now.getMonth(), now.getDate(), hour, minute, 0))
}
inboundRecords.push({
  id: recordId++,
  materialId: 4,
  materialCode: 'WZ004',
  materialName: 'A4打印纸',
  quantity: 50,
  supplier: '晨光办公直营',
  operator: '系统管理员',
  remark: '月度常规补货',
  createdAt: todayAt(9, 15)
})
outboundRecords.push({
  id: recordId++,
  materialId: 2,
  materialCode: 'WZ002',
  materialName: '绝缘胶带',
  quantity: 8,
  department: '设备维修部',
  recipient: '王强',
  operator: '系统管理员',
  remark: '车间电气检修领用',
  createdAt: todayAt(10, 5)
})

// ============================================================
// 工具函数
// ============================================================

function ok(data, extra = {}) {
  return { code: 200, msg: 'success', data, ...extra }
}

function fail(code, msg) {
  return { code, msg, data: null }
}

function sortByCreatedDesc(list) {
  return [...list].sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
}

function sanitizeUser(user) {
  if (!user) return null
  const { password, ...rest } = user
  return rest
}

function getCurrentUser(headers = {}) {
  const auth = headers.Authorization || headers.authorization || ''
  const matched = /mock_token_(\d+)_/.exec(auth)
  if (!matched) return null
  return users.find((u) => u.id === Number(matched[1])) || null
}

function paginate(list, params = {}) {
  const page = Math.max(1, Number(params.pageNum ?? params.page ?? 1))
  const pageSize = Math.max(1, Number(params.pageSize ?? 10))
  const start = (page - 1) * pageSize
  return {
    records: list.slice(start, start + pageSize),
    total: list.length,
    pageNum: page,
    pageSize
  }
}

function sumBy(list, field) {
  return list.reduce((total, item) => total + Number(item[field] || 0), 0)
}

function nextMaterialCode() {
  const max = materials.reduce((acc, item) => {
    const num = Number(String(item.code).replace(/\D/g, ''))
    return Number.isFinite(num) ? Math.max(acc, num) : acc
  }, 0)
  return 'WZ' + String(max + 1).padStart(3, '0')
}

// ============================================================
// 路由处理
// ============================================================

export async function mockRequest(config = {}) {
  const method = (config.method || 'get').toLowerCase()
  const [rawPath, rawQuery = ''] = String(config.url || '').split('?')
  const query = Object.fromEntries(new URLSearchParams(rawQuery))
  const params = { ...query, ...(config.params || {}) }
  const data = config.data || {}
  const headers = config.headers || {}

  await new Promise((resolve) => setTimeout(resolve, 120))

  // ---------- 认证 ----------
  if (rawPath === '/api/auth/login' && method === 'post') {
    const user = users.find(
      (item) => item.username === data.username && item.password === data.password
    )
    if (!user) return fail(400, '用户名或密码错误')
    if (user.status !== 1) return fail(400, '该账号已被禁用')
    return ok({
      token: `mock_token_${user.id}_${Date.now()}`,
      userId: user.id,
      username: user.username,
      realName: user.realName,
      role: user.role
    })
  }

  if (rawPath === '/api/auth/me' && method === 'get') {
    const user = getCurrentUser(headers)
    if (!user) return fail(401, '登录已过期，请重新登录')
    return ok(sanitizeUser(user))
  }

  if (rawPath === '/api/auth/logout' && method === 'post') {
    return ok(null)
  }

  if (rawPath === '/api/auth/password' && method === 'put') {
    const user = getCurrentUser(headers)
    if (!user) return fail(401, '登录已过期，请重新登录')
    if (user.password !== data.oldPassword) return fail(400, '原密码不正确')
    user.password = data.newPassword
    return ok(null)
  }

  // ---------- 物资 ----------
  if (rawPath === '/api/materials' && method === 'get') {
    let list = [...materials]
    const keyword = String(params.keyword || '').trim().toLowerCase()
    if (keyword) {
      list = list.filter((item) =>
        item.name.toLowerCase().includes(keyword) ||
        item.code.toLowerCase().includes(keyword) ||
        String(item.specs || '').toLowerCase().includes(keyword)
      )
    }
    const category = params.category ?? params.categoryId
    if (category) list = list.filter((item) => item.category === category)
    list.sort((a, b) => b.id - a.id)
    return ok(paginate(list, params))
  }

  const materialById = rawPath.match(/^\/api\/materials\/(\d+)$/)
  if (materialById && method === 'get') {
    const material = materials.find((item) => item.id === Number(materialById[1]))
    return material ? ok(material) : fail(404, '物资不存在')
  }

  const materialByCode = rawPath.match(/^\/api\/materials\/code\/([^/]+)$/)
  if (materialByCode && method === 'get') {
    const material = materials.find((item) => item.code === decodeURIComponent(materialByCode[1]))
    return material ? ok(material) : fail(404, '物资不存在')
  }

  if (rawPath === '/api/materials' && method === 'post') {
    const code = data.code && String(data.code).trim() ? String(data.code).trim() : nextMaterialCode()
    if (materials.some((item) => item.code === code)) return fail(400, '物资编码已存在')
    if (!data.name) return fail(400, '物资名称不能为空')
    if (!data.unit) return fail(400, '计量单位不能为空')
    const material = {
      id: Math.max(0, ...materials.map((item) => item.id)) + 1,
      code,
      name: data.name,
      specs: data.specs || '',
      unit: data.unit,
      category: data.category || '其它',
      photo: data.photo || '',
      stock: Number(data.stock || 0),
      minStock: Number(data.minStock || 0),
      description: data.description || '',
      createdAt: fmt(new Date()),
      updatedAt: fmt(new Date())
    }
    materials.push(material)
    return ok(material)
  }

  if (materialById && method === 'put') {
    const material = materials.find((item) => item.id === Number(materialById[1]))
    if (!material) return fail(404, '物资不存在')
    if (data.code && data.code !== material.code &&
      materials.some((item) => item.code === data.code && item.id !== material.id)) {
      return fail(400, '物资编码已被占用')
    }
    Object.assign(material, {
      code: data.code || material.code,
      name: data.name ?? material.name,
      specs: data.specs ?? material.specs,
      unit: data.unit ?? material.unit,
      category: data.category ?? material.category,
      photo: data.photo ?? material.photo,
      stock: data.stock != null ? Number(data.stock) : material.stock,
      minStock: data.minStock != null ? Number(data.minStock) : material.minStock,
      description: data.description ?? material.description,
      updatedAt: fmt(new Date())
    })
    return ok(material)
  }

  if (materialById && method === 'delete') {
    const id = Number(materialById[1])
    const index = materials.findIndex((item) => item.id === id)
    if (index < 0) return fail(404, '物资不存在')
    materials.splice(index, 1)
    for (let i = inboundRecords.length - 1; i >= 0; i--) {
      if (inboundRecords[i].materialId === id) inboundRecords.splice(i, 1)
    }
    for (let i = outboundRecords.length - 1; i >= 0; i--) {
      if (outboundRecords[i].materialId === id) outboundRecords.splice(i, 1)
    }
    return ok(null)
  }

  // ---------- 入库 ----------
  if (rawPath === '/api/inbound-records' && method === 'get') {
    let list = sortByCreatedDesc(inboundRecords)
    if (params.materialId) list = list.filter((r) => r.materialId === Number(params.materialId))
    if (params.startDate) list = list.filter((r) => r.createdAt >= `${params.startDate} 00:00:00`)
    if (params.endDate) list = list.filter((r) => r.createdAt <= `${params.endDate} 23:59:59`)
    return ok(paginate(list, params))
  }

  if (rawPath === '/api/inbound-records' && method === 'post') {
    const material = materials.find((item) => item.id === Number(data.materialId))
    if (!material) return fail(404, '物资不存在')
    const quantity = Number(data.quantity)
    if (!quantity || quantity <= 0) return fail(400, '入库数量必须大于 0')
    const record = {
      id: recordId++,
      materialId: material.id,
      materialCode: material.code,
      materialName: material.name,
      quantity,
      supplier: data.supplier || '',
      operator: getCurrentUser(headers)?.realName || '系统管理员',
      remark: data.remark || '',
      createdAt: fmt(new Date())
    }
    inboundRecords.push(record)
    material.stock += quantity
    material.updatedAt = fmt(new Date())
    return ok(record)
  }

  // ---------- 出库 ----------
  if (rawPath === '/api/outbound-records' && method === 'get') {
    let list = sortByCreatedDesc(outboundRecords)
    if (params.materialId) list = list.filter((r) => r.materialId === Number(params.materialId))
    if (params.department) list = list.filter((r) => String(r.department || '').includes(params.department))
    if (params.startDate) list = list.filter((r) => r.createdAt >= `${params.startDate} 00:00:00`)
    if (params.endDate) list = list.filter((r) => r.createdAt <= `${params.endDate} 23:59:59`)
    return ok(paginate(list, params))
  }

  if (rawPath === '/api/outbound-records' && method === 'post') {
    const material = materials.find((item) => item.id === Number(data.materialId))
    if (!material) return fail(404, '物资不存在')
    const quantity = Number(data.quantity)
    if (!quantity || quantity <= 0) return fail(400, '出库数量必须大于 0')
    if (material.stock < quantity) return fail(400, `库存不足，当前库存仅剩 ${material.stock}`)
    const record = {
      id: recordId++,
      materialId: material.id,
      materialCode: material.code,
      materialName: material.name,
      quantity,
      department: data.department || '',
      recipient: data.recipient || '',
      operator: getCurrentUser(headers)?.realName || '系统管理员',
      remark: data.remark || '',
      createdAt: fmt(new Date())
    }
    outboundRecords.push(record)
    material.stock -= quantity
    material.updatedAt = fmt(new Date())
    return ok(record)
  }

  // ---------- 统计 ----------
  if (rawPath === '/api/statistics/dashboard' && method === 'get') {
    const today = dateOnly(now)
    const lowStockMaterials = materials
      .filter((item) => item.stock <= item.minStock)
      .sort((a, b) => a.stock - b.stock)
    return ok({
      totalMaterials: materials.length,
      totalStock: sumBy(materials, 'stock'),
      lowStockCount: lowStockMaterials.length,
      todayInbound: sumBy(inboundRecords.filter((r) => r.createdAt.startsWith(today)), 'quantity'),
      todayOutbound: sumBy(outboundRecords.filter((r) => r.createdAt.startsWith(today)), 'quantity'),
      recentInbound: sortByCreatedDesc(inboundRecords).slice(0, 5),
      recentOutbound: sortByCreatedDesc(outboundRecords).slice(0, 5),
      lowStockMaterials
    })
  }

  if (rawPath === '/api/statistics/category' && method === 'get') {
    const map = new Map()
    materials.forEach((item) => {
      const category = item.category || '未分类'
      if (!map.has(category)) map.set(category, { category, count: 0, totalStock: 0 })
      const row = map.get(category)
      row.count += 1
      row.totalStock += Number(item.stock || 0)
    })
    return ok([...map.values()].sort((a, b) => b.totalStock - a.totalStock))
  }

  if (rawPath === '/api/statistics/monthly-trend' && method === 'get') {
    const months = Math.max(1, Number(params.months || 12))
    const labels = []
    const inbound = []
    const outbound = []
    for (let i = months - 1; i >= 0; i--) {
      const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
      const key = monthKey(date)
      labels.push(key)
      inbound.push(sumBy(inboundRecords.filter((r) => r.createdAt.startsWith(key)), 'quantity'))
      outbound.push(sumBy(outboundRecords.filter((r) => r.createdAt.startsWith(key)), 'quantity'))
    }
    return ok({ months: labels, inbound, outbound })
  }

  if (rawPath === '/api/statistics/daily-trend' && method === 'get') {
    const days = Math.max(1, Number(params.days || 7))
    const labels = []
    const inbound = []
    const outbound = []
    for (let i = days - 1; i >= 0; i--) {
      const date = new Date(now.getFullYear(), now.getMonth(), now.getDate() - i)
      const key = dateOnly(date)
      labels.push(`${pad(date.getMonth() + 1)}-${pad(date.getDate())}`)
      inbound.push(sumBy(inboundRecords.filter((r) => r.createdAt.startsWith(key)), 'quantity'))
      outbound.push(sumBy(outboundRecords.filter((r) => r.createdAt.startsWith(key)), 'quantity'))
    }
    return ok({ days: labels, inbound, outbound })
  }

  if (rawPath === '/api/statistics/top-flow' && method === 'get') {
    const limit = Math.max(1, Number(params.limit || 10))
    const rows = materials
      .map((material) => ({
        materialCode: material.code,
        materialName: material.name,
        inboundTotal: sumBy(inboundRecords.filter((r) => r.materialId === material.id), 'quantity'),
        outboundTotal: sumBy(outboundRecords.filter((r) => r.materialId === material.id), 'quantity')
      }))
      .filter((row) => row.inboundTotal > 0 || row.outboundTotal > 0)
      .sort((a, b) => (b.inboundTotal + b.outboundTotal) - (a.inboundTotal + a.outboundTotal))
      .slice(0, limit)
    return ok(rows)
  }

  // ---------- 用户 ----------
  if (rawPath === '/api/users' && method === 'get') {
    let list = [...users]
    if (params.keyword) {
      const keyword = String(params.keyword).toLowerCase()
      list = list.filter((user) =>
        user.username.toLowerCase().includes(keyword) ||
        String(user.realName || '').toLowerCase().includes(keyword)
      )
    }
    return ok(paginate(list.map(sanitizeUser), params))
  }

  const userById = rawPath.match(/^\/api\/users\/(\d+)$/)
  if (userById && method === 'get') {
    const user = users.find((item) => item.id === Number(userById[1]))
    return user ? ok(sanitizeUser(user)) : fail(404, '用户不存在')
  }

  if (rawPath === '/api/users' && method === 'post') {
    if (users.some((item) => item.username === data.username)) return fail(400, '用户名已存在')
    if (!data.username) return fail(400, '用户名不能为空')
    const user = {
      id: Math.max(0, ...users.map((item) => item.id)) + 1,
      username: data.username,
      password: data.password || '123456',
      realName: data.realName || data.username,
      role: data.role || 'operator',
      phone: data.phone || '',
      email: data.email || '',
      status: data.status === 0 ? 0 : 1,
      createdAt: fmt(new Date())
    }
    users.push(user)
    return ok(sanitizeUser(user))
  }

  if (userById && method === 'put') {
    const user = users.find((item) => item.id === Number(userById[1]))
    if (!user) return fail(404, '用户不存在')
    if (data.username && users.some((item) => item.username === data.username && item.id !== user.id)) {
      return fail(400, '用户名已存在')
    }
    Object.assign(user, {
      username: data.username ?? user.username,
      realName: data.realName ?? user.realName,
      role: data.role ?? user.role,
      phone: data.phone ?? user.phone,
      email: data.email ?? user.email,
      status: data.status != null ? Number(data.status) : user.status
    })
    if (data.password) user.password = data.password
    return ok(sanitizeUser(user))
  }

  if (userById && method === 'delete') {
    const id = Number(userById[1])
    const index = users.findIndex((item) => item.id === id)
    if (index < 0) return fail(404, '用户不存在')
    if (id === 1) return fail(400, '内置管理员账号不可删除')
    users.splice(index, 1)
    return ok(null)
  }

  return fail(404, `Mock 未实现接口：${method.toUpperCase()} ${rawPath}`)
}

export const mockMode = true
