<template>
  <ContentWrap
    ><el-form ref="queryRef" :model="query" inline class="-mb-15px">
      <el-form-item label="应用" prop="appId"
        ><el-select v-model="query.appId" clearable class="!w-220px"
          ><el-option v-for="a in apps" :key="a.id" :label="a.name" :value="a.id" /></el-select
      ></el-form-item>
      <el-form-item label="场景" prop="sceneCode"
        ><el-input v-model="query.sceneCode" clearable class="!w-220px"
      /></el-form-item>
      <el-form-item
        ><el-button @click="search"><Icon icon="ep:search" class="mr-5px" />搜索</el-button
        ><el-button @click="reset">重置</el-button
        ><el-button
          type="primary"
          plain
          @click="openForm()"
          v-hasPermi="['platform:model-route:create']"
          ><Icon icon="ep:plus" class="mr-5px" />新增路由</el-button
        ></el-form-item
      >
    </el-form></ContentWrap
  >
  <ContentWrap>
    <el-alert
      class="mb-15px"
      type="info"
      :closable="false"
      title="路由只保存产品场景到芋道 AI 模型的映射；产品业务模块通过 appKey + sceneCode 查询，不要写死供应商。"
    />
    <el-table v-loading="loading" :data="list"
      ><el-table-column label="应用" prop="appName" min-width="130" /><el-table-column
        label="场景编码"
        prop="sceneCode"
        min-width="150"
      /><el-table-column label="主模型" width="180"
        ><template #default="s">{{ modelName(s.row.primaryModelId) }}</template></el-table-column
      ><el-table-column label="失败降级" min-width="180"
        ><template #default="s"
          ><el-tag v-for="id in s.row.fallbackModelIds" :key="id" class="mr-5px">{{
            modelName(id)
          }}</el-tag
          ><span v-if="!s.row.fallbackModelIds?.length">-</span></template
        ></el-table-column
      ><el-table-column label="默认扣费" prop="unitCost" width="100" /><el-table-column
        label="状态"
        width="90"
        ><template #default="s"
          ><dict-tag
            :type="DICT_TYPE.COMMON_STATUS"
            :value="s.row.status" /></template></el-table-column
      ><el-table-column label="操作" width="150" fixed="right"
        ><template #default="s"
          ><el-button
            link
            type="primary"
            @click="openForm(s.row.id)"
            v-hasPermi="['platform:model-route:update']"
            >编辑</el-button
          ><el-button
            link
            type="danger"
            @click="remove(s.row.id)"
            v-hasPermi="['platform:model-route:delete']"
            >删除</el-button
          ></template
        ></el-table-column
      ></el-table
    >
    <Pagination
      :total="total"
      v-model:page="query.pageNo"
      v-model:limit="query.pageSize"
      @pagination="load"
    />
  </ContentWrap>
  <Dialog v-model="dialog" :title="form.id ? '编辑模型路由' : '新增模型路由'" width="760px"
    ><el-form ref="formRef" :model="form" :rules="rules" label-width="110px" v-loading="saving">
      <el-form-item label="应用" prop="appId"
        ><el-select v-model="form.appId" class="w-full"
          ><el-option v-for="a in apps" :key="a.id" :label="a.name" :value="a.id" /></el-select
      ></el-form-item>
      <el-form-item label="场景编码" prop="sceneCode"
        ><el-input v-model="form.sceneCode" placeholder="例如 chat.general"
      /></el-form-item>
      <el-form-item label="主模型" prop="primaryModelId"
        ><el-select v-model="form.primaryModelId" filterable class="w-full"
          ><el-option
            v-for="m in models"
            :key="m.id"
            :label="`${m.name} (${m.model})`"
            :value="m.id" /></el-select
      ></el-form-item>
      <el-form-item label="降级模型"
        ><el-select v-model="form.fallbackModelIds" multiple filterable class="w-full"
          ><el-option
            v-for="m in models"
            :key="m.id"
            :label="`${m.name} (${m.model})`"
            :value="m.id" /></el-select
      ></el-form-item>
      <el-form-item label="默认扣费" prop="unitCost"
        ><el-input-number v-model="form.unitCost" :min="0" :precision="0"
      /></el-form-item>
      <el-form-item label="系统提示词"
        ><el-input v-model="form.systemPrompt" type="textarea" :rows="6"
      /></el-form-item>
      <el-form-item label="状态"
        ><el-radio-group v-model="form.status"
          ><el-radio
            v-for="d in getIntDictOptions(DICT_TYPE.COMMON_STATUS)"
            :key="d.value"
            :value="d.value"
            >{{ d.label }}</el-radio
          ></el-radio-group
        ></el-form-item
      ><el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item> </el-form
    ><template #footer
      ><el-button type="primary" :disabled="saving" @click="submit">确定</el-button
      ><el-button @click="dialog = false">取消</el-button></template
    ></Dialog
  >
</template>
<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { CommonStatusEnum } from '@/utils/constants'
import * as Api from '@/api/platform'
import { ModelApi, type ModelVO } from '@/api/ai/model/model'
defineOptions({ name: 'PlatformModelRoute' })
const message = useMessage(),
  loading = ref(false),
  saving = ref(false),
  dialog = ref(false),
  total = ref(0),
  queryRef = ref(),
  formRef = ref()
const apps = ref<Api.PlatformAppVO[]>([]),
  models = ref<ModelVO[]>([]),
  list = ref<Api.PlatformModelRouteVO[]>([])
const query = reactive({ pageNo: 1, pageSize: 10, appId: undefined, sceneCode: undefined })
const empty = (): Api.PlatformModelRouteVO => ({
  appId: undefined as any,
  sceneCode: '',
  primaryModelId: undefined as any,
  fallbackModelIds: [],
  unitCost: 1,
  status: CommonStatusEnum.ENABLE
})
const form = ref<Api.PlatformModelRouteVO>(empty())
const rules = {
  appId: [{ required: true, message: '请选择应用' }],
  sceneCode: [{ required: true, message: '请输入场景编码' }],
  primaryModelId: [{ required: true, message: '请选择主模型' }],
  unitCost: [{ required: true }]
}
const modelName = (id: number) => {
  const m = models.value.find((x) => x.id === id)
  return m ? `${m.name} (${m.model})` : `#${id}`
}
const load = async () => {
  loading.value = true
  try {
    const d = await Api.getModelRoutePage(query)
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
  if (id) form.value = await Api.getModelRoute(id)
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
}
const submit = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    form.value.id ? await Api.updateModelRoute(form.value) : await Api.createModelRoute(form.value)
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
    await Api.deleteModelRoute(id)
    message.success('删除成功')
    await load()
  } catch {}
}
onMounted(async () => {
  ;[apps.value, models.value] = await Promise.all([Api.getAppList(), ModelApi.getModelSimpleList()])
  await load()
})
</script>
