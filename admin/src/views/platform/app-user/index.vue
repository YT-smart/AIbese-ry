<template>
  <ContentWrap
    ><el-form ref="queryRef" :model="query" inline class="-mb-15px">
      <el-form-item label="应用" prop="appId"
        ><el-select v-model="query.appId" clearable class="!w-220px"
          ><el-option v-for="a in apps" :key="a.id" :label="a.name" :value="a.id" /></el-select
      ></el-form-item>
      <el-form-item label="用户编号" prop="userId"
        ><el-input-number v-model="query.userId" :min="1" :controls="false" class="!w-180px"
      /></el-form-item>
      <el-form-item label="状态" prop="status"
        ><el-select v-model="query.status" clearable class="!w-140px"
          ><el-option
            v-for="d in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="d.value"
            :label="d.label"
            :value="d.value" /></el-select
      ></el-form-item>
      <el-form-item
        ><el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button
        ><el-button @click="reset">重置</el-button></el-form-item
      >
    </el-form></ContentWrap
  >
  <ContentWrap
    ><el-table v-loading="loading" :data="list"
      ><el-table-column label="应用" prop="appName" min-width="140" /><el-table-column
        label="用户编号"
        prop="userId"
        width="110" /><el-table-column
        label="昵称"
        prop="nickname"
        min-width="130" /><el-table-column
        label="手机"
        prop="mobile"
        min-width="130" /><el-table-column
        label="首次渠道"
        prop="registerChannel"
        width="110" /><el-table-column
        label="最近活跃"
        prop="lastActiveTime"
        width="180"
        :formatter="dateFormatter" /><el-table-column label="状态" width="90"
        ><template #default="s"
          ><dict-tag
            :type="DICT_TYPE.COMMON_STATUS"
            :value="s.row.status" /></template></el-table-column
      ><el-table-column
        label="首次进入"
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
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import * as Api from '@/api/platform'
defineOptions({ name: 'PlatformAppUser' })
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
  status: undefined
})
const load = async () => {
  loading.value = true
  try {
    const d = await Api.getAppUserPage(query)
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
