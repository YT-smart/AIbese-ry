<template>
  <ContentWrap>
    <el-form ref="queryRef" :model="query" inline class="-mb-15px">
      <el-form-item label="应用" prop="appId"
        ><el-select v-model="query.appId" clearable filterable class="!w-220px"
          ><el-option v-for="a in apps" :key="a.id" :label="a.name" :value="a.id" /></el-select
      ></el-form-item>
      <el-form-item label="套餐名称" prop="name"
        ><el-input v-model="query.name" clearable class="!w-220px" @keyup.enter="search"
      /></el-form-item>
      <el-form-item label="状态" prop="status"
        ><el-select v-model="query.status" clearable class="!w-160px"
          ><el-option
            v-for="d in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="d.value"
            :label="d.label"
            :value="d.value" /></el-select
      ></el-form-item>
      <el-form-item
        ><el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button
        ><el-button @click="reset">重置</el-button
        ><el-button type="primary" plain @click="openForm()" v-hasPermi="['platform:plan:create']"
          ><Icon icon="ep:plus" class="mr-5px" />新增套餐</el-button
        ></el-form-item
      >
    </el-form>
  </ContentWrap>
  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="应用" prop="appName" min-width="130" /><el-table-column
        label="编码"
        prop="code"
        min-width="120"
      /><el-table-column label="套餐" prop="name" min-width="150" />
      <el-table-column label="类型" width="110"
        ><template #default="s"
          ><el-tag :type="s.row.planType === 'subscription' ? 'success' : 'primary'">{{
            s.row.planType === 'subscription' ? '订阅' : '充值包'
          }}</el-tag></template
        ></el-table-column
      >
      <el-table-column label="额度" prop="unitAmount" width="110" /><el-table-column
        label="售价"
        width="100"
        ><template #default="s">¥{{ (s.row.price / 100).toFixed(2) }}</template></el-table-column
      >
      <el-table-column label="有效天数" prop="validDays" width="100"
        ><template #default="s">{{ s.row.validDays || '-' }}</template></el-table-column
      >
      <el-table-column label="状态" width="90"
        ><template #default="s"
          ><dict-tag :type="DICT_TYPE.COMMON_STATUS" :value="s.row.status" /></template
      ></el-table-column>
      <el-table-column label="操作" width="150" fixed="right"
        ><template #default="s"
          ><el-button
            link
            type="primary"
            @click="openForm(s.row.id)"
            v-hasPermi="['platform:plan:update']"
            >编辑</el-button
          ><el-button
            link
            type="danger"
            @click="remove(s.row.id)"
            v-hasPermi="['platform:plan:delete']"
            >删除</el-button
          ></template
        ></el-table-column
      > </el-table
    ><Pagination
      :total="total"
      v-model:page="query.pageNo"
      v-model:limit="query.pageSize"
      @pagination="load"
    />
  </ContentWrap>
  <Dialog v-model="dialog" :title="form.id ? '编辑套餐' : '新增套餐'" width="680px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" v-loading="saving">
      <el-form-item label="所属应用" prop="appId"
        ><el-select v-model="form.appId" filterable class="w-full"
          ><el-option v-for="a in apps" :key="a.id" :label="a.name" :value="a.id" /></el-select
      ></el-form-item>
      <el-form-item label="套餐编码" prop="code"
        ><el-input v-model="form.code" placeholder="例如 MONTHLY_PRO" /></el-form-item
      ><el-form-item label="套餐名称" prop="name"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="套餐类型" prop="planType"
        ><el-radio-group v-model="form.planType"
          ><el-radio value="topup">充值包</el-radio
          ><el-radio value="subscription">订阅</el-radio></el-radio-group
        ></el-form-item
      >
      <el-form-item label="赠送额度" prop="unitAmount"
        ><el-input-number v-model="form.unitAmount" :min="0" :precision="0" class="!w-full"
      /></el-form-item>
      <el-form-item label="售价（分）" prop="price"
        ><el-input-number v-model="form.price" :min="0" :precision="0" class="!w-full"
      /></el-form-item>
      <el-form-item label="划线价（分）"
        ><el-input-number v-model="form.originalPrice" :min="0" :precision="0" class="!w-full"
      /></el-form-item>
      <el-form-item v-if="form.planType === 'subscription'" label="有效天数"
        ><el-input-number v-model="form.validDays" :min="1" :precision="0" class="!w-full"
      /></el-form-item>
      <el-form-item label="权益说明"
        ><el-input-tag v-model="form.features" placeholder="输入一项后回车"
      /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态"
        ><el-radio-group v-model="form.status"
          ><el-radio
            v-for="d in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="d.value"
            :value="d.value"
            >{{ d.label }}</el-radio
          ></el-radio-group
        ></el-form-item
      > </el-form
    ><template #footer
      ><el-button type="primary" :disabled="saving" @click="submit">确定</el-button
      ><el-button @click="dialog = false">取消</el-button></template
    >
  </Dialog>
</template>
<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { CommonStatusEnum } from '@/utils/constants'
import * as Api from '@/api/platform'
defineOptions({ name: 'PlatformPlan' })
const message = useMessage(),
  loading = ref(false),
  saving = ref(false),
  dialog = ref(false),
  total = ref(0),
  queryRef = ref(),
  formRef = ref()
const apps = ref<Api.PlatformAppVO[]>([]),
  list = ref<Api.PlatformPlanVO[]>([])
const query = reactive({
  pageNo: 1,
  pageSize: 10,
  appId: undefined,
  name: undefined,
  status: undefined
})
const empty = (): Api.PlatformPlanVO => ({
  appId: undefined as any,
  code: '',
  name: '',
  planType: 'topup',
  unitAmount: 0,
  price: 0,
  features: [],
  sort: 0,
  status: CommonStatusEnum.ENABLE
})
const form = ref<Api.PlatformPlanVO>(empty())
const rules = {
  appId: [{ required: true, message: '请选择应用' }],
  code: [{ required: true, message: '请输入套餐编码' }],
  name: [{ required: true, message: '请输入套餐名称' }],
  planType: [{ required: true }],
  unitAmount: [{ required: true }],
  price: [{ required: true }]
}
const load = async () => {
  loading.value = true
  try {
    const d = await Api.getPlanPage(query)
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
const openForm = async (id?: number) => {
  form.value = empty()
  if (id) form.value = await Api.getPlan(id)
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
}
const submit = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    form.value.id ? await Api.updatePlan(form.value) : await Api.createPlan(form.value)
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
    await Api.deletePlan(id)
    message.success('删除成功')
    await load()
  } catch {}
}
onMounted(async () => {
  apps.value = await Api.getAppList()
  await load()
})
</script>
