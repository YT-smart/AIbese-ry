<template>
  <div class="aibase-home">
    <section class="hero">
      <div>
        <p class="eyebrow">AI PRODUCT FOUNDATION</p>
        <h1>AIbase 运营后台</h1>
        <p>欢迎回来，{{ username }}。这里统一管理多个 AI 产品的用户、计费、模型与运营配置。</p>
      </div>
      <el-button type="primary" size="large" @click="go('/platform/app')">管理产品</el-button>
    </section>

    <section class="panel">
      <header>
        <div>
          <h2>产品运营</h2>
          <p>一套后台，管理多个独立 AI 产品</p>
        </div>
      </header>
      <div class="entry-grid">
        <button v-for="item in productEntries" :key="item.path" @click="go(item.path)">
          <span class="entry-icon"><Icon :icon="item.icon" :size="24" /></span>
          <span class="entry-copy">
            <strong>{{ item.title }}</strong>
            <small>{{ item.description }}</small>
          </span>
          <Icon icon="ep:arrow-right" class="arrow" />
        </button>
      </div>
    </section>

    <section class="panel">
      <header>
        <div>
          <h2>公共能力</h2>
          <p>会员、支付、模型接入和系统配置</p>
        </div>
      </header>
      <div class="settings-grid">
        <button v-for="item in baseEntries" :key="item.path" @click="go(item.path)">
          <Icon :icon="item.icon" :size="20" />
          <span>{{ item.title }}</span>
        </button>
      </div>
    </section>
  </div>
</template>

<script lang="ts" setup>
import { useUserStore } from '@/store/modules/user'

defineOptions({ name: 'Index' })

const router = useRouter()
const userStore = useUserStore()
const username = computed(() => userStore.getUser.nickname || '管理员')

const productEntries = [
  {
    title: '应用管理',
    description: '产品标识、钱包范围与状态',
    icon: 'ep:grid',
    path: '/platform/app'
  },
  {
    title: '套餐管理',
    description: '售价、额度和有效期',
    icon: 'ep:tickets',
    path: '/platform/plan'
  },
  {
    title: '产品用户',
    description: '查看用户在各产品的状态',
    icon: 'ep:user-filled',
    path: '/platform/app-user'
  },
  {
    title: '钱包与流水',
    description: '余额、累计收支和不可变账本',
    icon: 'ep:wallet',
    path: '/platform/wallet'
  },
  {
    title: 'AI 用量',
    description: '预扣、确认、取消和成本',
    icon: 'ep:data-analysis',
    path: '/platform/usage'
  },
  {
    title: '套餐订单',
    description: '支付状态与权益发放',
    icon: 'ep:shopping-cart',
    path: '/platform/order'
  },
  {
    title: '模型路由',
    description: '按产品和场景选择模型',
    icon: 'ep:connection',
    path: '/platform/model-route'
  }
]

const baseEntries = [
  { title: '会员用户', icon: 'ep:user', path: '/member/user' },
  { title: '支付应用', icon: 'ep:credit-card', path: '/pay/app' },
  { title: '支付订单', icon: 'ep:list', path: '/pay/order' },
  { title: 'AI 模型', icon: 'ep:cpu', path: '/ai/model/model' },
  { title: '模型密钥', icon: 'ep:key', path: '/ai/model/api-key' },
  { title: '管理员', icon: 'ep:avatar', path: '/system/user' },
  { title: '角色权限', icon: 'ep:lock', path: '/system/role' },
  { title: '文件存储', icon: 'ep:folder-opened', path: '/infra/file-config' }
]

const go = (path: string) => router.push(path)
</script>

<style scoped lang="scss">
.aibase-home {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  padding: 34px 38px;
  color: #fff;
  background: linear-gradient(125deg, #163d67 0%, #256a92 58%, #2d8d9d 100%);
  border-radius: 18px;
  box-shadow: 0 14px 36px rgb(28 91 128 / 20%);
}

.hero h1 {
  margin: 4px 0 10px;
  font-size: 30px;
}

.hero p:last-child {
  max-width: 720px;
  margin: 0;
  color: rgb(255 255 255 / 82%);
  line-height: 1.7;
}

.eyebrow {
  margin: 0;
  color: rgb(255 255 255 / 65%);
  font-size: 12px;
  letter-spacing: 0.16em;
}

.panel {
  padding: 24px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 16px;
}

.panel header {
  margin-bottom: 18px;
}

.panel h2 {
  margin: 0 0 5px;
  font-size: 19px;
}

.panel header p {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.entry-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.entry-grid button {
  display: flex;
  align-items: center;
  gap: 13px;
  min-width: 0;
  padding: 18px;
  color: inherit;
  text-align: left;
  background: var(--el-fill-color-lighter);
  border: 1px solid transparent;
  border-radius: 13px;
  cursor: pointer;
  transition: 0.2s ease;
}

.entry-grid button:hover {
  background: #f0f8fa;
  border-color: #a4ccd5;
  transform: translateY(-2px);
}

.entry-icon {
  display: grid;
  flex: 0 0 44px;
  height: 44px;
  color: #1d7187;
  background: #dff1f5;
  border-radius: 12px;
  place-items: center;
}

.entry-copy {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: 5px;
}

.entry-copy small {
  overflow: hidden;
  color: var(--el-text-color-secondary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow {
  color: var(--el-text-color-placeholder);
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.settings-grid button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 13px 10px;
  color: var(--el-text-color-regular);
  background: transparent;
  border: 1px solid var(--el-border-color);
  border-radius: 10px;
  cursor: pointer;
}

.settings-grid button:hover {
  color: #1d7187;
  border-color: #6aa8b6;
}

@media (max-width: 1000px) {
  .entry-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .settings-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .hero {
    align-items: flex-start;
    flex-direction: column;
    padding: 26px;
  }
  .entry-grid,
  .settings-grid {
    grid-template-columns: 1fr;
  }
}
</style>
