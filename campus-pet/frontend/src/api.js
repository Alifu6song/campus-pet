const API_BASE = 'http://localhost:8080/api'

const demoUsers = [
  { id: 1, username: 'admin', realName: '平台管理员', role: 'ADMIN', college: '管理学院', grade: '教师', phone: '13000000000', enabled: true },
  { id: 2, username: 'student01', realName: '宋思畅', role: 'STUDENT', college: '管理学院', grade: '2023级', phone: '13072783672', enabled: true },
  { id: 3, username: 'helper01', realName: '齐偲', role: 'STUDENT', college: '管理学院', grade: '2023级', phone: '15671676190', enabled: true }
]

const demoPets = [
  {
    id: 1,
    name: '糯米',
    type: '猫',
    breed: '中华田园猫',
    age: 2,
    photoUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=900&q=80',
    description: '性格亲人，已完成基础免疫，寒假需要临时寄养。',
    vaccineStatus: 'COMPLETE',
    reviewStatus: 'APPROVED',
    owner: demoUsers[1]
  },
  {
    id: 2,
    name: '奶盖',
    type: '狗',
    breed: '比熊',
    age: 1,
    photoUrl: 'https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=900&q=80',
    description: '待管理员审核的宠物档案，用于展示后台审核流程。',
    vaccineStatus: 'PARTIAL',
    reviewStatus: 'PENDING',
    owner: demoUsers[2]
  }
]

const demoFosterRequests = [
  {
    id: 1,
    pet: demoPets[0],
    requester: demoUsers[1],
    startDate: '2026-06-05',
    endDate: '2026-06-20',
    location: '黄家湖校区北苑',
    requirements: '每日喂食两次，保持猫砂清洁，可提供猫粮和猫砂。',
    status: 'APPROVED'
  }
]

const demoAdoptions = [
  {
    id: 1,
    title: '图书馆附近橘猫寻找领养',
    animalType: '猫',
    location: '图书馆东侧草坪',
    contact: 'helper01 / 15671676190',
    photoUrl: 'https://images.unsplash.com/photo-1573865526739-10659fec78a5?auto=format&fit=crop&w=900&q=80',
    description: '亲人、健康状态良好，已由志愿者临时照看，希望寻找稳定领养人。',
    status: 'APPROVED',
    publisher: demoUsers[2]
  }
]

const demoArticles = [
  { id: 1, title: '假期寄养前需要准备什么', category: '寄养指南', coverUrl: 'https://images.unsplash.com/photo-1450778869180-41d0601e046e?auto=format&fit=crop&w=900&q=80', content: '提前准备宠物档案、疫苗记录、日常饮食说明、应急联系人和常用药品。寄养双方应确认时间、地点、费用和突发情况处理方式。' },
  { id: 2, title: '宿舍养宠风险与责任清单', category: '责任养宠', coverUrl: 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=900&q=80', content: '宿舍空间有限，养宠需要考虑噪音、卫生、过敏、安全和校规约束。平台鼓励合规登记、科学照护和不弃养承诺。' },
  { id: 3, title: '校园流浪动物救助流程', category: '公益领养', coverUrl: 'https://images.unsplash.com/photo-1508675801627-066ac4346a7b?auto=format&fit=crop&w=900&q=80', content: '发现疑似受伤或需要救助的动物时，先记录位置和状态，再联系志愿者或校内管理人员，避免盲目抓捕造成二次伤害。' }
]

const demoState = {
  users: demoUsers,
  pets: demoPets,
  fosterRequests: demoFosterRequests,
  adoptions: demoAdoptions,
  articles: demoArticles,
  logs: []
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`)
  }
  const payload = await response.json()
  if (payload.code !== 0) {
    throw new Error(payload.message || '请求失败')
  }
  return payload.data
}

export async function loadDashboard() {
  try {
    const [pets, fosterRequests, adoptions, articles, stats, users, pendingPets] = await Promise.all([
      request('/pets'),
      request('/foster/requests'),
      request('/adoption'),
      request('/articles'),
      request('/admin/stats'),
      request('/admin/users'),
      request('/admin/pets/pending')
    ])
    return { pets, fosterRequests, adoptions, articles, stats, users, pendingPets, source: 'backend' }
  } catch {
    return {
      pets: demoState.pets,
      fosterRequests: demoState.fosterRequests,
      adoptions: demoState.adoptions,
      articles: demoState.articles,
      users: demoState.users,
      pendingPets: demoState.pets.filter((pet) => pet.reviewStatus === 'PENDING'),
      stats: buildDemoStats(),
      source: 'demo'
    }
  }
}

export async function login(username, password) {
  try {
    return await request('/user/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    })
  } catch {
    const user = demoState.users.find((item) => item.username === username)
    if (user && (password === '123456' || password === 'admin123')) {
      return user
    }
    throw new Error('账号或密码错误')
  }
}

export async function createPet(form) {
  try {
    return await request('/pets', { method: 'POST', body: JSON.stringify(form) })
  } catch {
    const owner = demoState.users.find((user) => user.id === Number(form.ownerId)) || demoState.users[1]
    const pet = { id: Date.now(), ...form, owner, reviewStatus: 'PENDING' }
    demoState.pets.unshift(pet)
    return pet
  }
}

export async function createFosterRequest(form) {
  if (form.endDate <= form.startDate) {
    throw new Error('寄养结束时间必须晚于开始时间')
  }
  try {
    return await request('/foster/requests', { method: 'POST', body: JSON.stringify(form) })
  } catch {
    const pet = demoState.pets.find((item) => item.id === Number(form.petId)) || demoState.pets[0]
    const requester = demoState.users.find((item) => item.id === Number(form.requesterId)) || demoState.users[1]
    const foster = { id: Date.now(), ...form, pet, requester, status: 'PENDING' }
    demoState.fosterRequests.unshift(foster)
    return foster
  }
}

export async function approvePet(id, actor = 'admin') {
  try {
    return await request(`/admin/pets/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status: 'APPROVED', actor })
    })
  } catch {
    const pet = demoState.pets.find((item) => item.id === id)
    if (pet) {
      pet.reviewStatus = 'APPROVED'
      demoState.logs.unshift({ id: Date.now(), actor, action: 'PET_APPROVED', targetType: 'pet', targetId: id, createdAt: new Date().toISOString() })
    }
    return pet
  }
}

function buildDemoStats() {
  return {
    users: demoState.users.length,
    pets: demoState.pets.length,
    pendingPets: demoState.pets.filter((pet) => pet.reviewStatus === 'PENDING').length,
    fosterRequests: demoState.fosterRequests.length,
    adoptionPosts: demoState.adoptions.length,
    articles: demoState.articles.length
  }
}
