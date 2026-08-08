<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import api, { errorMessage } from './api'

const accessToken = ref(localStorage.getItem('accessToken'))
const currentUser = ref(readStoredUser())
const posts = ref([])
const loading = ref(false)
const notice = ref('')
const error = ref('')
const authMode = ref('login')
const editingProfile = ref(false)

const loginForm = reactive({ phone: '', password: '' })
const registerForm = reactive({
  phone: '',
  userName: '',
  email: '',
  password: '',
  coverImage: '',
  biography: ''
})
const profileForm = reactive({ userName: '', email: '', coverImage: '', biography: '' })
const postForm = reactive({ content: '', image: '' })
const editingPostId = ref(null)
const editForm = reactive({ content: '', image: '' })
const commentDrafts = reactive({})
const loggedIn = computed(() => Boolean(accessToken.value && currentUser.value))

function readStoredUser() {
  try {
    const raw = localStorage.getItem('currentUser')
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

function saveUser(user) {
  localStorage.setItem('currentUser', JSON.stringify(user))
  currentUser.value = user
}

function saveAuth(authResponse) {
  localStorage.setItem('accessToken', authResponse.token)
  accessToken.value = authResponse.token
  saveUser(authResponse.user)
}

function syncProfileForm() {
  Object.assign(profileForm, {
    userName: currentUser.value?.userName || '',
    email: currentUser.value?.email || '',
    coverImage: currentUser.value?.coverImage || '',
    biography: currentUser.value?.biography || ''
  })
}

async function loadProfile() {
  if (!accessToken.value) return
  try {
    const { data } = await api.get('/profile')
    saveUser(data)
    syncProfileForm()
  } catch (e) {
    handleAuthError(e)
  }
}

function beginProfileEdit() {
  syncProfileForm()
  editingProfile.value = true
}

function cancelProfileEdit() {
  editingProfile.value = false
  syncProfileForm()
}

async function updateProfile() {
  clearMessages()
  try {
    const { data } = await api.put('/profile', {
      userName: profileForm.userName,
      email: profileForm.email || null,
      coverImage: profileForm.coverImage || null,
      biography: profileForm.biography || null
    })
    saveUser(data)
    editingProfile.value = false
    showNotice('個人資料已更新')
    await loadPosts()
  } catch (e) {
    handleAuthError(e)
  }
}

function logout() {
  localStorage.removeItem('accessToken')
  localStorage.removeItem('currentUser')
  accessToken.value = null
  currentUser.value = null
  editingPostId.value = null
  editingProfile.value = false
  showNotice('已登出')
}

async function login() {
  clearMessages()
  try {
    const { data } = await api.post('/auth/login', loginForm)
    saveAuth(data)
    loginForm.password = ''
    syncProfileForm()
    showNotice(`歡迎回來，${data.user.userName}`)
    await Promise.all([loadProfile(), loadPosts()])
  } catch (e) {
    error.value = errorMessage(e)
  }
}

async function register() {
  clearMessages()
  try {
    const payload = {
      ...registerForm,
      email: registerForm.email || null,
      coverImage: registerForm.coverImage || null,
      biography: registerForm.biography || null
    }
    const { data } = await api.post('/auth/register', payload)
    saveAuth(data)
    Object.assign(registerForm, {
      phone: '', userName: '', email: '', password: '', coverImage: '', biography: ''
    })
    syncProfileForm()
    showNotice(`註冊完成，歡迎 ${data.user.userName}`)
    await loadPosts()
  } catch (e) {
    error.value = errorMessage(e)
  }
}

async function loadPosts() {
  loading.value = true
  error.value = ''
  try {
    const { data } = await api.get('/posts')
    posts.value = data
  } catch (e) {
    error.value = errorMessage(e)
  } finally {
    loading.value = false
  }
}

async function createPost() {
  clearMessages()
  try {
    await api.post('/posts', { content: postForm.content, image: postForm.image || null })
    postForm.content = ''
    postForm.image = ''
    showNotice('文章已發布')
    await loadPosts()
  } catch (e) {
    handleAuthError(e)
  }
}

function beginEdit(post) {
  editingPostId.value = post.postId
  editForm.content = post.content
  editForm.image = post.image || ''
}

function cancelEdit() {
  editingPostId.value = null
  editForm.content = ''
  editForm.image = ''
}

async function updatePost(postId) {
  clearMessages()
  try {
    await api.put(`/posts/${postId}`, { content: editForm.content, image: editForm.image || null })
    cancelEdit()
    showNotice('文章已更新')
    await loadPosts()
  } catch (e) {
    handleAuthError(e)
  }
}

async function deletePost(postId) {
  if (!window.confirm('確定要刪除這篇文章及其所有留言嗎？')) return
  clearMessages()
  try {
    await api.delete(`/posts/${postId}`)
    showNotice('文章與留言已刪除')
    await loadPosts()
  } catch (e) {
    handleAuthError(e)
  }
}

async function createComment(postId) {
  clearMessages()
  const content = commentDrafts[postId] || ''
  try {
    await api.post(`/posts/${postId}/comments`, { content })
    commentDrafts[postId] = ''
    showNotice('留言已新增')
    await loadPosts()
  } catch (e) {
    handleAuthError(e)
  }
}

function isOwner(post) {
  return currentUser.value?.userId === post.userId
}

function handleAuthError(e) {
  if (e?.response?.status === 401) {
    logout()
    error.value = '登入已失效，請重新登入'
    return
  }
  error.value = errorMessage(e)
}

function formatDate(value) {
  if (!value) return ''
  return new Intl.DateTimeFormat('zh-TW', {
    year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit'
  }).format(new Date(value))
}

function clearMessages() {
  notice.value = ''
  error.value = ''
}

function showNotice(message) {
  notice.value = message
  error.value = ''
}

onMounted(async () => {
  await loadPosts()
  if (accessToken.value) await loadProfile()
})
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <h1>簡易社群媒體平台</h1>
      <div v-if="loggedIn" class="user-box">
        <div>
          <strong>{{ currentUser.userName }}</strong>
          <span>{{ currentUser.phone }}</span>
        </div>
        <button class="secondary" type="button" @click="logout">登出</button>
      </div>
    </header>

    <main>
      <p v-if="notice" class="message success">{{ notice }}</p>
      <p v-if="error" class="message error">{{ error }}</p>

      <section v-if="!loggedIn" class="panel auth-panel">
        <div class="tab-row">
          <button :class="{ active: authMode === 'login' }" type="button" @click="authMode = 'login'">登入</button>
          <button :class="{ active: authMode === 'register' }" type="button" @click="authMode = 'register'">註冊</button>
        </div>

        <form v-if="authMode === 'login'" class="form-grid" @submit.prevent="login">
          <label>手機號碼<input v-model.trim="loginForm.phone" required autocomplete="tel" placeholder="0912345678" /></label>
          <label>密碼<input v-model="loginForm.password" required type="password" autocomplete="current-password" /></label>
          <button class="primary" type="submit">登入</button>
          <small>示範帳號：0912345678／Demo1234!</small>
        </form>

        <form v-else class="form-grid two-columns" @submit.prevent="register">
          <label>手機號碼＊<input v-model.trim="registerForm.phone" required autocomplete="tel" /></label>
          <label>使用者名稱＊<input v-model.trim="registerForm.userName" required maxlength="50" /></label>
          <label>Email<input v-model.trim="registerForm.email" type="email" maxlength="255" autocomplete="email" /></label>
          <label>密碼＊<input v-model="registerForm.password" required minlength="8" maxlength="72" type="password" autocomplete="new-password" /></label>
          <label class="full-width">封面圖片網址<input v-model.trim="registerForm.coverImage" type="url" maxlength="500" placeholder="https://..." /></label>
          <label class="full-width">自我介紹<textarea v-model="registerForm.biography" maxlength="500" rows="3"></textarea></label>
          <button class="primary full-width" type="submit">建立帳號</button>
        </form>
      </section>

      <section v-if="loggedIn" class="panel profile-card">
        <img
          v-if="currentUser.coverImage"
          class="cover-image"
          :src="currentUser.coverImage"
          alt="個人封面圖片"
          loading="lazy"
          referrerpolicy="no-referrer"
        />
        <div v-else class="cover-placeholder">尚未設定封面圖片</div>

        <div class="profile-body">
          <div class="profile-heading">
            <div>
              <h2>{{ currentUser.userName }}</h2>
              <p class="profile-meta">{{ currentUser.phone }}<span v-if="currentUser.email"> · {{ currentUser.email }}</span></p>
            </div>
            <button v-if="!editingProfile" class="secondary" type="button" @click="beginProfileEdit">編輯個人資料</button>
          </div>
          <p v-if="!editingProfile" class="biography">{{ currentUser.biography || '尚未填寫自我介紹。' }}</p>

          <form v-else class="form-grid profile-edit-form" @submit.prevent="updateProfile">
            <label>使用者名稱＊<input v-model.trim="profileForm.userName" required maxlength="50" /></label>
            <label>Email<input v-model.trim="profileForm.email" type="email" maxlength="255" /></label>
            <label class="full-width">封面圖片網址<input v-model.trim="profileForm.coverImage" type="url" maxlength="500" placeholder="https://..." /></label>
            <label class="full-width">自我介紹<textarea v-model="profileForm.biography" maxlength="500" rows="3"></textarea></label>
            <div class="action-row full-width">
              <button class="primary" type="submit">儲存個人資料</button>
              <button class="secondary" type="button" @click="cancelProfileEdit">取消</button>
            </div>
          </form>
        </div>
      </section>

      <section v-if="loggedIn" class="panel composer">
        <h2>新增發文</h2>
        <form @submit.prevent="createPost">
          <textarea v-model="postForm.content" required maxlength="5000" rows="4" placeholder="分享一些內容……"></textarea>
          <input v-model.trim="postForm.image" type="url" maxlength="500" placeholder="圖片網址（選填，僅 http/https）" />
          <button class="primary" type="submit">發布文章</button>
        </form>
      </section>

      <section class="feed-heading">
        <h2>所有發文</h2>
        <button class="secondary" type="button" @click="loadPosts">重新整理</button>
      </section>

      <p v-if="loading" class="empty-state">載入中……</p>
      <p v-else-if="posts.length === 0" class="empty-state">目前還沒有文章。</p>

      <article v-for="post in posts" :key="post.postId" class="panel post-card">
        <header class="post-header">
          <div><strong>{{ post.userName }}</strong><span>{{ formatDate(post.createdAt) }}</span></div>
          <div v-if="loggedIn && isOwner(post)" class="action-row">
            <button class="text-button" type="button" @click="beginEdit(post)">編輯</button>
            <button class="text-button danger" type="button" @click="deletePost(post.postId)">刪除</button>
          </div>
        </header>

        <form v-if="editingPostId === post.postId" class="edit-form" @submit.prevent="updatePost(post.postId)">
          <textarea v-model="editForm.content" required maxlength="5000" rows="4"></textarea>
          <input v-model.trim="editForm.image" type="url" maxlength="500" placeholder="圖片網址（選填）" />
          <div class="action-row"><button class="primary" type="submit">儲存</button><button class="secondary" type="button" @click="cancelEdit">取消</button></div>
        </form>

        <template v-else>
          <p class="post-content">{{ post.content }}</p>
          <img v-if="post.image" class="post-image" :src="post.image" alt="文章圖片" loading="lazy" referrerpolicy="no-referrer" />
        </template>

        <section class="comments">
          <h3>留言（{{ post.comments.length }}）</h3>
          <div v-for="comment in post.comments" :key="comment.commentId" class="comment-item">
            <div><strong>{{ comment.userName }}</strong><span>{{ formatDate(comment.createdAt) }}</span></div>
            <p>{{ comment.content }}</p>
          </div>
          <form v-if="loggedIn" class="comment-form" @submit.prevent="createComment(post.postId)">
            <input v-model="commentDrafts[post.postId]" required maxlength="1000" placeholder="新增留言……" />
            <button class="primary" type="submit">留言</button>
          </form>
          <p v-else class="login-hint">登入後即可留言。</p>
        </section>
      </article>
    </main>
  </div>
</template>
