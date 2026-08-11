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
      ><el-form-item label="订单号" prop="orderNo"
        ><el-input v-model="query.orderNo" clearable class="!w-220px" /></el-form-item
      ><el-form-item label="状态" prop="status"
        ><el-select v-model="query.status" clearable class="!w-150px"
          ><el-option label="待支付" :value="0" /><el-option label="已支付" :value="10" /><el-option
            label="已关闭"
            :value="20" /><el-option label="已退款" :value="30" /></el-select></el-form-item
      ><el-form-item
        ><el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button
        ><el-button @click="reset">重置</el-button></el-form-item
      ></el-form
    ></ContentWrap
  ><ContentWrap
    ><el-table v-loading="loading" :data="list"
      ><el-table-column label="订单号" prop="orderNo" min-width="190" /><el-table-column
        label="应用"
        prop="appName"
        min-width="120" /><el-table-column label="用户" prop="userId" width="100" /><el-table-column
        label="套餐"
        prop="planName"
        min-width="140" /><el-table-column label="金额" width="100"
        ><template #default="s"
          >¥{{ (s.row.payAmount / 100).toFixed(2) }}</template
        ></el-table-column
      ><el-table-column label="状态" width="100"
        ><template #default="s"
          ><el-tag
            :type="s.row.status === 10 ? 'success' : s.row.status === 0 ? 'warning' : 'info'"
            >{{ statusName(s.row.status) }}</el-tag
          ></template
        ></el-table-column
      ><el-table-column label="支付单" prop="payOrderId" min-width="150" /><el-table-column
        label="支付时间"
        prop="payTime"
        width="180"
        :formatter="dateFormatter" /><el-table-column
        label="创建时间"
        prop="createTime"
        width="180"
        :formatter="dateFormatter" /></el-table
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
defineOptions({ name: 'PlatformOrder' })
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
  orderNo: undefined,
  status: undefined
})
const statusName = (v: number) =>
  ({ 0: '待支付', 10: '已支付', 20: '已关闭', 30: '已退款' })[v] || v
const load = async () => {
  loading.value = true
  try {
    const d = await Api.getOrderPage(query)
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
