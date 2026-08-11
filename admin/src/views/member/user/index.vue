<template>
  <div class="page-heading">
    <div>
      <h2>小程序用户</h2>
      <p>查询和维护所有 AI 产品共享会员的基本账号信息与启用状态。</p>
    </div>
  </div>

  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px">
      <el-form-item label="用户昵称" prop="nickname">
        <el-input
          v-model="queryParams.nickname"
          class="!w-220px"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          class="!w-220px"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-150px" clearable>
          <el-option
            v-for="item in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="注册时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />查询</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="用户编号" prop="id" width="110" />
      <el-table-column label="用户" min-width="210">
        <template #default="{ row }">
          <div class="user-cell">
            <el-avatar :size="40" :src="row.avatar">{{ row.nickname?.slice(0, 1) }}</el-avatar>
            <div
              ><strong>{{ row.nickname || '未设置昵称' }}</strong
              ><small>{{ row.mobile || '未绑定手机号' }}</small></div
            >
          </div>
        </template>
      </el-table-column>
      <el-table-column label="真实姓名" prop="name" min-width="120" />
      <el-table-column label="邮箱" prop="email" min-width="180" show-overflow-tooltip />
      <el-table-column label="积分" prop="point" width="90" align="center" />
      <el-table-column label="状态" prop="status" width="90" align="center">
        <template #default="{ row }"
          ><dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="row.status"
        /></template>
      </el-table-column>
      <el-table-column label="最近登录" prop="loginDate" :formatter="dateFormatter" width="175" />
      <el-table-column label="注册时间" prop="createTime" :formatter="dateFormatter" width="175" />
      <el-table-column label="操作" width="90" fixed="right" align="center">
        <template #default="{ row }">
          <el-button
            v-hasPermi="['member:user:update']"
            link
            type="primary"
            @click="openForm('update', row.id)"
            >编辑</el-button
          >
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <UserForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import * as UserApi from '@/api/member/user'
import UserForm from './UserForm.vue'

defineOptions({ name: 'MemberUser' })

const loading = ref(true)
const total = ref(0)
const list = ref<UserApi.UserVO[]>([])
const queryFormRef = ref()
const formRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  nickname: undefined as string | undefined,
  mobile: undefined as string | undefined,
  status: undefined as number | undefined,
  createTime: [] as string[]
})

const getList = async () => {
  loading.value = true
  try {
    const data = await UserApi.getUserPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const openForm = (type: string, id?: number) => formRef.value?.open(type, id)

onMounted(getList)
</script>

<style scoped lang="scss">
.page-heading {
  padding: 8px 4px 22px;
}
.page-heading h2 {
  margin: 0 0 8px;
  font-size: 24px;
}
.page-heading p {
  margin: 0;
  color: var(--el-text-color-secondary);
}
.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-cell strong,
.user-cell small {
  display: block;
}
.user-cell small {
  margin-top: 4px;
  color: var(--el-text-color-secondary);
}
</style>
