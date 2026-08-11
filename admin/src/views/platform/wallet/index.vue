<template>
  <ContentWrap>
    <el-alert
      type="warning"
      :closable="false"
      title="钱包流水是审计账本，只允许追加；严禁直接 UPDATE 余额或流水表。人工调整必须填写原因。"
    />
  </ContentWrap>

  <ContentWrap>
    <el-tabs v-model="tab" @tab-change="tabChanged">
      <el-tab-pane label="钱包账户" name="account">
        <el-form ref="accountQueryRef" :model="accountQuery" inline>
          <el-form-item label="应用" prop="appId">
            <el-select v-model="accountQuery.appId" clearable class="!w-220px">
              <el-option v-for="app in apps" :key="app.id" :label="app.name" :value="app.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="用户编号" prop="userId">
            <el-input-number
              v-model="accountQuery.userId"
              :controls="false"
              :min="1"
              class="!w-180px"
            />
          </el-form-item>
          <el-form-item>
            <el-button @click="searchAccounts">
              <Icon icon="ep:search" class="mr-5px" />搜索
            </el-button>
            <el-button @click="resetAccounts">重置</el-button>
            <el-button
              v-hasPermi="['platform:wallet:adjust']"
              type="primary"
              plain
              @click="openAdjust"
            >
              人工调整
            </el-button>
          </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="accounts">
          <el-table-column label="账户" prop="id" width="90" />
          <el-table-column label="用户" prop="userId" width="100" />
          <el-table-column label="昵称" prop="nickname" min-width="120" />
          <el-table-column label="手机" prop="mobile" min-width="130" />
          <el-table-column label="钱包范围" prop="scopeName" min-width="150" />
          <el-table-column label="当前余额" prop="balance" min-width="120">
            <template #default="scope">
              <span class="font-bold text-primary">{{ scope.row.balance }}</span>
            </template>
          </el-table-column>
          <el-table-column label="累计发放" prop="totalGranted" width="120" />
          <el-table-column label="累计净消耗" prop="totalUsed" width="120" />
          <el-table-column
            label="创建时间"
            prop="createTime"
            width="180"
            :formatter="dateFormatter"
          />
        </el-table>
        <Pagination
          v-model:page="accountQuery.pageNo"
          v-model:limit="accountQuery.pageSize"
          :total="accountTotal"
          @pagination="loadAccounts"
        />
      </el-tab-pane>

      <el-tab-pane label="不可变流水" name="ledger">
        <el-form ref="ledgerQueryRef" :model="ledgerQuery" inline>
          <el-form-item label="应用" prop="appId">
            <el-select v-model="ledgerQuery.appId" clearable class="!w-220px">
              <el-option v-for="app in apps" :key="app.id" :label="app.name" :value="app.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="用户编号" prop="userId">
            <el-input-number
              v-model="ledgerQuery.userId"
              :controls="false"
              :min="1"
              class="!w-180px"
            />
          </el-form-item>
          <el-form-item label="业务类型" prop="bizType">
            <el-select v-model="ledgerQuery.bizType" clearable class="!w-180px">
              <el-option v-for="item in bizTypes" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="searchLedgers">
              <Icon icon="ep:search" class="mr-5px" />搜索
            </el-button>
            <el-button @click="resetLedgers">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="ledgers">
          <el-table-column label="时间" prop="createTime" width="180" :formatter="dateFormatter" />
          <el-table-column label="应用" prop="appName" min-width="120" />
          <el-table-column label="用户" prop="userId" width="100" />
          <el-table-column label="变更" prop="changeAmount" width="110">
            <template #default="scope">
              <span :class="scope.row.changeAmount > 0 ? 'text-success' : 'text-error'">
                {{ scope.row.changeAmount > 0 ? '+' : '' }}{{ scope.row.changeAmount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="变更后" prop="balanceAfter" width="110" />
          <el-table-column label="业务类型" prop="bizType" width="150" />
          <el-table-column label="业务编号" prop="bizId" min-width="160" />
          <el-table-column label="备注" prop="remark" min-width="180" show-overflow-tooltip />
        </el-table>
        <Pagination
          v-model:page="ledgerQuery.pageNo"
          v-model:limit="ledgerQuery.pageSize"
          :total="ledgerTotal"
          @pagination="loadLedgers"
        />
      </el-tab-pane>
    </el-tabs>
  </ContentWrap>

  <Dialog v-model="dialog" title="人工调整钱包" width="560px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="应用" prop="appId">
        <el-select v-model="form.appId" class="w-full">
          <el-option v-for="app in apps" :key="app.id" :label="app.name" :value="app.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户编号" prop="userId">
        <el-input-number v-model="form.userId" :min="1" :precision="0" class="!w-full" />
      </el-form-item>
      <el-form-item label="变更额度" prop="changeAmount">
        <el-input-number v-model="form.changeAmount" :precision="0" class="!w-full" />
        <div class="text-12px text-gray-500">正数增加，负数扣减</div>
      </el-form-item>
      <el-form-item label="调整原因" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" :disabled="saving" @click="submit">确定</el-button>
      <el-button @click="dialog = false">取消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as Api from '@/api/platform'

defineOptions({ name: 'PlatformWallet' })

interface WalletAccount {
  id: number
  userId: number
  nickname?: string
  mobile?: string
  scopeName: string
  balance: number
  totalGranted: number
  totalUsed: number
  createTime: Date
}

interface WalletLedger {
  id: number
  appName?: string
  userId: number
  changeAmount: number
  balanceAfter: number
  bizType: string
  bizId: string
  remark?: string
  createTime: Date
}

const message = useMessage()
const tab = ref('account')
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const apps = ref<Api.PlatformAppVO[]>([])
const accounts = ref<WalletAccount[]>([])
const ledgers = ref<WalletLedger[]>([])
const accountTotal = ref(0)
const ledgerTotal = ref(0)
const accountQueryRef = ref()
const ledgerQueryRef = ref()
const formRef = ref()

const accountQuery = reactive({
  pageNo: 1,
  pageSize: 10,
  appId: undefined as number | undefined,
  userId: undefined as number | undefined
})
const ledgerQuery = reactive({
  pageNo: 1,
  pageSize: 10,
  appId: undefined as number | undefined,
  userId: undefined as number | undefined,
  bizType: undefined as string | undefined
})
const bizTypes = ['plan_grant', 'usage_reserve', 'usage_refund', 'admin_adjust']
const form = reactive({
  appId: undefined as number | undefined,
  userId: undefined as number | undefined,
  changeAmount: 0,
  remark: ''
})
const rules = {
  appId: [{ required: true, message: '请选择应用' }],
  userId: [{ required: true, message: '请输入用户编号' }],
  changeAmount: [
    {
      required: true,
      validator: (_rule: unknown, value: number, callback: (error?: Error) => void) =>
        value === 0 ? callback(new Error('变更额度不能为 0')) : callback()
    }
  ],
  remark: [{ required: true, message: '必须填写调整原因' }]
}

const loadAccounts = async () => {
  loading.value = true
  try {
    const data = await Api.getWalletAccountPage(accountQuery)
    accounts.value = data.list
    accountTotal.value = data.total
  } finally {
    loading.value = false
  }
}

const loadLedgers = async () => {
  loading.value = true
  try {
    const data = await Api.getWalletLedgerPage(ledgerQuery)
    ledgers.value = data.list
    ledgerTotal.value = data.total
  } finally {
    loading.value = false
  }
}

const searchAccounts = () => {
  accountQuery.pageNo = 1
  loadAccounts()
}

const resetAccounts = () => {
  accountQueryRef.value?.resetFields()
  searchAccounts()
}

const searchLedgers = () => {
  ledgerQuery.pageNo = 1
  loadLedgers()
}

const resetLedgers = () => {
  ledgerQueryRef.value?.resetFields()
  searchLedgers()
}

const tabChanged = (name: string | number) => {
  if (name === 'account') {
    loadAccounts()
  } else {
    loadLedgers()
  }
}

const openAdjust = () => {
  Object.assign(form, { appId: undefined, userId: undefined, changeAmount: 0, remark: '' })
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const submit = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    await Api.adjustWallet(form)
    message.success('调整成功')
    dialog.value = false
    await Promise.all([loadAccounts(), loadLedgers()])
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  apps.value = await Api.getAppList()
  await loadAccounts()
})
</script>
