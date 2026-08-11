<template>
  <ContentWrap
    ><el-form ref="queryRef" :model="query" inline class="-mb-15px"
      ><el-form-item label="应用" prop="appId"
        ><el-select v-model="query.appId" clearable class="!w-220px"
          ><el-option
            v-for="a in apps"
            :key="a.id"
            :label="a.name"
            :value="a.id" /></el-select></el-form-item
      ><el-form-item label="用户" prop="userId"
        ><el-input-number
          v-model="query.userId"
          :controls="false"
          :min="1"
          class="!w-160px" /></el-form-item
      ><el-form-item label="场景" prop="sceneCode"
        ><el-input v-model="query.sceneCode" clearable class="!w-180px" /></el-form-item
      ><el-form-item label="状态" prop="status"
        ><el-select v-model="query.status" clearable class="!w-150px"
          ><el-option label="已预扣" :value="0" /><el-option label="已确认" :value="10" /><el-option
            label="已退回"
            :value="20" /></el-select></el-form-item
      ><el-form-item
        ><el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button
        ><el-button @click="reset">重置</el-button></el-form-item
      ></el-form
    ></ContentWrap
  ><ContentWrap
    ><el-table v-loading="loading" :data="list"
      ><el-table-column
        label="时间"
        prop="createTime"
        width="180"
        :formatter="dateFormatter" /><el-table-column
        label="应用"
        prop="appName"
        min-width="120" /><el-table-column label="用户" prop="userId" width="100" /><el-table-column
        label="场景"
        prop="sceneCode"
        min-width="130" /><el-table-column
        label="扣费"
        prop="costUnits"
        width="90" /><el-table-column label="状态" width="100"
        ><template #default="s"
          ><el-tag
            :type="s.row.status === 10 ? 'success' : s.row.status === 20 ? 'info' : 'warning'"
            >{{ statusName(s.row.status) }}</el-tag
          ></template
        ></el-table-column
      ><el-table-column label="模型" prop="aiModelId" width="100" /><el-table-column
        label="供应商"
        prop="provider"
        width="110" /><el-table-column label="输入/输出 Token" width="150"
        ><template #default="s"
          >{{ s.row.inputTokens ?? '-' }} / {{ s.row.outputTokens ?? '-' }}</template
        ></el-table-column
      ><el-table-column
        label="请求编号"
        prop="requestId"
        min-width="160"
        show-overflow-tooltip /><el-table-column
        label="错误"
        prop="errorMessage"
        min-width="160"
        show-overflow-tooltip /></el-table
    ><Pagination
      :total="total"
      v-model:page="query.pageNo"
      v-model:limit="query.pageSize"
      @pagination="load"
  /></ContentWrap>
</template>
<script setup lang="ts">
import { dateFormatter } from '@/utils/formatTime'
import * as Api from '@/api/platform'
defineOptions({ name: 'PlatformUsage' })
const loading = ref(false),
  total = ref(0),
  list = ref<any[]>([]),
  apps = ref<Api.PlatformAppVO[]>([]),
  queryRef = ref()
const query = reactive({
  pageNo: 1,
  pageSize: 10,
  appId: undefined,
  userId: undefined,
  sceneCode: undefined,
  status: undefined
})
const statusName = (v: number) => ({ 0: '已预扣', 10: '已确认', 20: '已退回' })[v] || v
const load = async () => {
  loading.value = true
  try {
    const d = await Api.getUsagePage(query)
    list.value = d.list
    total.value = d.total
  } finally {
    loading.value = false
  }
}
const search = () => {
    query.pageNo = 1
    load()
  },
  reset = () => {
    queryRef.value?.resetFields()
    search()
  }
onMounted(async () => {
  apps.value = await Api.getAppList()
  await load()
})
</script>
