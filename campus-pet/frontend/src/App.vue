<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { approvePet, createFosterRequest, createPet, loadDashboard, login } from './api'

const activeView = ref('home')
const dataSource = ref('demo')
const currentUser = ref(null)
const message = ref('')
const state = reactive({
  pets: [],
  fosterRequests: [],
  adoptions: [],
  articles: [],
  users: [],
  pendingPets: [],
  stats: {}
})

const loginForm = reactive({ username: 'student01', password: '123456' })
const petForm = reactive({
  ownerId: 2,
  name: '',
  type: '猫',
  breed: '',
  age: 1,
  photoUrl: 'https://images.unsplash.com/photo-1518791841217-8f162f1e1131?auto=format&fit=crop&w=900&q=80',
  vaccineStatus: 'UNKNOWN',
  description: ''
})
const fosterForm = reactive({
  petId: 1,
  requesterId: 2,
  startDate: '2026-06-05',
  endDate: '2026-06-20',
  location: '',
  requirements: ''
})

const approvedPets = computed(() => state.pets.filter((pet) => pet.reviewStatus === 'APPROVED'))
const visibleFoster = computed(() => state.fosterRequests.filter((item) => item.status !== 'REJECTED'))
const visibleAdoptions = computed(() => state.adoptions.filter((item) => item.status !== 'REJECTED'))

onMounted(refresh)

async function refresh() {
  const payload = await loadDashboard()
  state.pets = payload.pets
  state.fosterRequests = payload.fosterRequests
  state.adoptions = payload.adoptions
  state.articles = payload.articles
  state.users = payload.users
  state.pendingPets = payload.pendingPets
  state.stats = payload.stats
  dataSource.value = payload.source
  if (!currentUser.value) {
    currentUser.value = state.users.find((user) => user.username === 'student01') || state.users[0]
  }
}

async function doLogin() {
  try {
    currentUser.value = await login(loginForm.username, loginForm.password)
    message.value = `已切换为 ${currentUser.value.realName}`
  } catch (error) {
    message.value = error.message
  }
}

async function submitPet() {
  try {
    await createPet({ ...petForm, ownerId: currentUser.value?.id || 2 })
    message.value = '宠物档案已提交，等待管理员审核'
    Object.assign(petForm, { name: '', breed: '', age: 1, description: '' })
    await refresh()
    activeView.value = 'admin'
  } catch (error) {
    message.value = error.message
  }
}

async function submitFoster() {
  try {
    await createFosterRequest({ ...fosterForm, requesterId: currentUser.value?.id || 2 })
    message.value = '寄养需求已发布，等待后台确认'
    Object.assign(fosterForm, { location: '', requirements: '' })
    await refresh()
  } catch (error) {
    message.value = error.message
  }
}

async function handleApprovePet(id) {
  await approvePet(id, currentUser.value?.username || 'admin')
  message.value = '宠物档案已审核通过'
  await refresh()
}

function switchRole(role) {
  if (role === 'ADMIN') {
    loginForm.username = 'admin'
    loginForm.password = 'admin123'
  } else {
    loginForm.username = 'student01'
    loginForm.password = '123456'
  }
  doLogin()
}
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <div>
        <p class="eyebrow">Campus Pet Service Platform</p>
        <h1>智宠校园</h1>
      </div>
      <nav aria-label="主导航">
        <button :class="{ active: activeView === 'home' }" @click="activeView = 'home'">首页</button>
        <button :class="{ active: activeView === 'student' }" @click="activeView = 'student'">学生端</button>
        <button :class="{ active: activeView === 'admin' }" @click="activeView = 'admin'">管理端</button>
        <button :class="{ active: activeView === 'docs' }" @click="activeView = 'docs'">项目文档</button>
      </nav>
    </header>

    <main>
      <section v-if="activeView === 'home'" class="hero">
        <div class="hero-copy">
          <span class="status-pill">{{ dataSource === 'backend' ? '后端已连接' : '演示数据模式' }}</span>
          <h2>让校园养宠从“私下解决”变成“可登记、可互助、可管理”。</h2>
          <p>
            平台基于前期大创和正大杯调研，将大学生宠物消费、假期寄养、流浪动物救助和科学养宠教育沉淀为可演示的网站 MVP。
          </p>
          <div class="hero-actions">
            <button class="primary" @click="activeView = 'student'">进入学生端</button>
            <button @click="activeView = 'admin'">查看管理后台</button>
          </div>
        </div>
        <img src="https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=1100&q=80" alt="校园宠物服务展示" />
      </section>

      <section class="stats-band">
        <article>
          <strong>{{ state.stats.pets || 0 }}</strong>
          <span>宠物档案</span>
        </article>
        <article>
          <strong>{{ state.stats.fosterRequests || 0 }}</strong>
          <span>寄养需求</span>
        </article>
        <article>
          <strong>{{ state.stats.adoptionPosts || 0 }}</strong>
          <span>领养信息</span>
        </article>
        <article>
          <strong>{{ state.stats.pendingPets || 0 }}</strong>
          <span>待审核</span>
        </article>
      </section>

      <p v-if="message" class="toast">{{ message }}</p>

      <section v-if="activeView === 'student'" class="workspace">
        <aside class="panel">
          <h2>账号</h2>
          <label>用户名<input v-model="loginForm.username" /></label>
          <label>密码<input v-model="loginForm.password" type="password" /></label>
          <button class="primary wide" @click="doLogin">登录</button>
          <div class="role-buttons">
            <button @click="switchRole('STUDENT')">学生演示</button>
            <button @click="switchRole('ADMIN')">管理员演示</button>
          </div>
          <p class="muted">当前：{{ currentUser?.realName }} / {{ currentUser?.role }}</p>
        </aside>

        <div class="content-grid">
          <section class="panel">
            <h2>宠物档案登记</h2>
            <div class="form-grid">
              <label>宠物名<input v-model="petForm.name" placeholder="如：糯米" /></label>
              <label>类型
                <select v-model="petForm.type">
                  <option>猫</option>
                  <option>狗</option>
                  <option>仓鼠</option>
                  <option>其他</option>
                </select>
              </label>
              <label>品种<input v-model="petForm.breed" placeholder="中华田园猫" /></label>
              <label>年龄<input v-model.number="petForm.age" type="number" min="0" /></label>
              <label>疫苗状态
                <select v-model="petForm.vaccineStatus">
                  <option value="COMPLETE">已完成</option>
                  <option value="PARTIAL">部分完成</option>
                  <option value="UNKNOWN">未知</option>
                </select>
              </label>
              <label>照片链接<input v-model="petForm.photoUrl" /></label>
            </div>
            <label>说明<textarea v-model="petForm.description" placeholder="健康情况、性格、照护注意事项"></textarea></label>
            <button class="primary" @click="submitPet">提交审核</button>
          </section>

          <section class="panel">
            <h2>寄养需求发布</h2>
            <div class="form-grid">
              <label>宠物
                <select v-model.number="fosterForm.petId">
                  <option v-for="pet in approvedPets" :key="pet.id" :value="pet.id">{{ pet.name }}</option>
                </select>
              </label>
              <label>开始日期<input v-model="fosterForm.startDate" type="date" /></label>
              <label>结束日期<input v-model="fosterForm.endDate" type="date" /></label>
              <label>地点<input v-model="fosterForm.location" placeholder="如：黄家湖校区北苑" /></label>
            </div>
            <label>照护要求<textarea v-model="fosterForm.requirements" placeholder="喂食、清洁、医疗、注意事项"></textarea></label>
            <button class="primary" @click="submitFoster">发布寄养</button>
          </section>
        </div>

        <section class="list-section">
          <h2>正在互助</h2>
          <div class="card-grid">
            <article v-for="item in visibleFoster" :key="item.id" class="item-card">
              <img :src="item.pet.photoUrl" alt="" />
              <div>
                <h3>{{ item.pet.name }} 的寄养需求</h3>
                <p>{{ item.startDate }} 至 {{ item.endDate }} · {{ item.location }}</p>
                <p>{{ item.requirements }}</p>
                <span class="tag">{{ item.status }}</span>
              </div>
            </article>
          </div>
        </section>

        <section class="list-section">
          <h2>领养与流浪动物</h2>
          <div class="card-grid">
            <article v-for="item in visibleAdoptions" :key="item.id" class="item-card">
              <img :src="item.photoUrl" alt="" />
              <div>
                <h3>{{ item.title }}</h3>
                <p>{{ item.location }} · {{ item.contact }}</p>
                <p>{{ item.description }}</p>
                <span class="tag">{{ item.status }}</span>
              </div>
            </article>
          </div>
        </section>

        <section class="list-section">
          <h2>科学养宠知识库</h2>
          <div class="article-grid">
            <article v-for="article in state.articles" :key="article.id" class="article-card">
              <img :src="article.coverUrl" alt="" />
              <h3>{{ article.title }}</h3>
              <span>{{ article.category }}</span>
              <p>{{ article.content }}</p>
            </article>
          </div>
        </section>
      </section>

      <section v-if="activeView === 'admin'" class="workspace">
        <section class="admin-head">
          <div>
            <p class="eyebrow">Admin Console</p>
            <h2>校园宠物管理后台</h2>
          </div>
          <button class="primary" @click="refresh">刷新数据</button>
        </section>

        <section class="list-section">
          <h2>宠物档案审核</h2>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>宠物</th>
                  <th>主人</th>
                  <th>类型</th>
                  <th>疫苗</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="pet in state.pets" :key="pet.id">
                  <td>{{ pet.name }}</td>
                  <td>{{ pet.owner?.realName }}</td>
                  <td>{{ pet.type }} / {{ pet.breed }}</td>
                  <td>{{ pet.vaccineStatus }}</td>
                  <td><span class="tag">{{ pet.reviewStatus }}</span></td>
                  <td>
                    <button v-if="pet.reviewStatus === 'PENDING'" @click="handleApprovePet(pet.id)">通过</button>
                    <span v-else class="muted">已处理</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section class="list-section">
          <h2>平台用户</h2>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>姓名</th>
                  <th>账号</th>
                  <th>角色</th>
                  <th>学院/年级</th>
                  <th>联系电话</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in state.users" :key="user.id">
                  <td>{{ user.realName }}</td>
                  <td>{{ user.username }}</td>
                  <td>{{ user.role }}</td>
                  <td>{{ user.college }} / {{ user.grade }}</td>
                  <td>{{ user.phone }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </section>

      <section v-if="activeView === 'docs'" class="docs-section">
        <h2>结项文档包</h2>
        <p>已在仓库中生成需求、开发、测试、结项展示和未来拓展文档，可直接用于后续修改成 Word/PDF。</p>
        <div class="doc-list">
          <span>docs/01-requirements.md<br />项目需求规格说明书</span>
          <span>docs/02-development.md<br />系统设计与开发文档</span>
          <span>docs/03-testing.md<br />测试文档</span>
          <span>docs/04-final-presentation.md<br />结项展示说明</span>
          <span>docs/05-roadmap.md<br />未来拓展方案</span>
        </div>
      </section>
    </main>
  </div>
</template>
