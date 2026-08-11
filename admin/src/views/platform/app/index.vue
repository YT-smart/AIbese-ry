<template>
  <ContentWrap>
    <el-form ref="queryRef" :model="query" inline class="-mb-15px">
      <el-form-item label="应用标识" prop="appKey"
        ><el-input v-model="query.appKey" clearable class="!w-220px" @keyup.enter="search"
      /></el-form-item>
      <el-form-item label="应用名称" prop="name"
        ><el-input v-model="query.name" clearable class="!w-220px" @keyup.enter="search"
      /></el-form-item>
      <el-form-item label="状态" prop="status"
        ><el-select v-model="query.status" clearable class="!w-160px"
          ><el-option
            v-for="item in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="item.value"
            :label="item.label"
            :value="item.value" /></el-select
      ></el-form-item>
      <el-form-item>
        <el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="reset"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button type="primary" plain @click="openForm()" v-hasPermi="['platform:app:create']"
          ><Icon icon="ep:plus" class="mr-5px" />新增应用</el-button
        >
      </el-form-item>
    </el-form>
  </ContentWrap>
  <ContentWrap>
    <el-alert
      class="mb-15px"
      type="info"
      :closable="false"
      title="租户用于客户/组织隔离；这里的应用用于同一租户下多个 AI 产品隔离。应用标识和钱包模式创建后不可修改。"
    />
    <el-table v-loading="loading" :data="list">
      <el-table-column label="编号" prop="id" width="90" />
      <el-table-column label="应用标识" prop="appKey" min-width="150" />
      <el-table-column label="应用名称" prop="name" min-width="160" />
      <el-table-column label="钱包模式" width="140"
        ><template #default="s"
          ><el-tag>{{ s.row.walletScope === 2 ? '租户共享' : '应用独立' }}</el-tag></template
        ></el-table-column
      >
      <el-table-column label="计费单位" prop="unitName" width="100" />
      <el-table-column label="支付应用" prop="payAppKey" min-width="140"
        ><template #default="s">{{ s.row.payAppKey || '-' }}</template></el-table-column
      >
      <el-table-column label="状态" width="90"
        ><template #default="s"
          ><dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="s.row.status" /></template
      ></el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="180" :formatter="dateFormatter" />
      <el-table-column label="操作" width="150" fixed="right"
        ><template #default="s">
          <el-button
            link
            type="primary"
            @click="openForm(s.row.id)"
            v-hasPermi="['platform:app:update']"
            >编辑</el-button
          >
          <el-button
            link
            type="danger"
            @click="remove(s.row.id)"
            v-hasPermi="['platform:app:delete']"
            >删除</el-button
          >
        </template></el-table-column
      >
    </el-table>
    <Pagination
      :total="total"
      v-model:page="query.pageNo"
      v-model:limit="query.pageSize"
      @pagination="load"
    />
  </ContentWrap>

  <Dialog v-model="dialog" :title="form.id ? '编辑应用' : '新增应用'" width="620px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" v-loading="saving">
      <el-form-item label="应用标识" prop="appKey"
        ><el-input v-model="form.appKey" :disabled="Boolean(form.id)" placeholder="例如 chat_pro"
      /></el-form-item>
      <el-form-item label="应用名称" prop="name"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="钱包模式" prop="walletScope"
        ><el-radio-group v-model="form.walletScope" :disabled="Boolean(form.id)"
          ><el-radio :value="1">应用独立</el-radio
          ><el-radio :value="2">租户内共享</el-radio></el-radio-group
        ></el-form-item
      >
      <el-form-item label="计费单位" prop="unitName"
        ><el-input v-model="form.unitName" placeholder="点、次、积分"
      /></el-form-item>
      <el-form-item label="支付应用标识" prop="payAppKey"
        ><el-input v-model="form.payAppKey" placeholder="对应支付管理中的 appKey；暂不支付可留空"
      /></el-form-item>
      <el-form-item label="状态" prop="status"
        ><el-radio-group v-model="form.status"
          ><el-radio
            v-for="item in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="item.value"
            :value="item.value"
            >{{ item.label }}</el-radio
          ></el-radio-group
        ></el-form-item
      >
      <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
    </el-form>
    <template #footer
      ><el-button type="primary" :disabled="saving" @click="submit">确定</el-button
      ><el-button @click="dialog = false">取消</el-button></template
    >
  </Dialog>
</template>

<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import { CommonStatusEnum } from '@/utils/constants'
import * as Api from '@/api/platform'

defineOptions({ name: 'PlatformApp' })
const message = useMessage()
const loading = ref(false),
  saving = ref(false),
  dialog = ref(false),
  total = ref(0)
const list = ref<Api.PlatformAppVO[]>([])
const queryRef = ref(),
  formRef = ref()
const query = reactive({
  pageNo: 1,
  pageSize: 10,
  appKey: undefined,
  name: undefined,
  status: undefined
})
const empty = (): Api.PlatformAppVO => ({
  appKey: '',
  name: '',
  walletScope: 1,
  unitName: '点',
  status: CommonStatusEnum.ENABLE
})
const form = ref<Api.PlatformAppVO>(empty())
const rules = {
  appKey: [{ required: true, message: '请输入应用标识', trigger: 'blur' }],
  name: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  walletScope: [{ required: true }],
  unitName: [{ required: true }],
  status: [{ required: true }]
}
const load = async () => {
  loading.value = true
  try {
    const data = await Api.getAppPage(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
const search = () => {
  query.pageNo = 1
  load()
}
const reset = () => {
  queryRef.value?.resetFields()
  search()
}
const openForm = async (id?: number) => {
  form.value = empty()
  if (id) form.value = await Api.getApp(id)
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
}
const submit = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    form.value.id ? await Api.updateApp(form.value) : await Api.createApp(form.value)
    message.success('保存成功')
    dialog.value = false
    await load()
  } finally {
    saving.value = false
  }
}
const remove = async (id: number) => {
  try {
    await message.delConfirm()
    await Api.deleteApp(id)
    message.success('删除成功')
    await load()
  } catch {}
}
onMounted(load)
</script>
