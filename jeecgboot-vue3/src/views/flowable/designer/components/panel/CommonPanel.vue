<template>
  <a-form layout="vertical" :model="form" size="small">
    <a-form-item :label="isProcess ? '流程标识' : '节点ID'">
      <a-input v-model:value="form.id" :disabled="isProcess && props.isEdit" @change="updateProperty('id')" />
    </a-form-item>
    <a-form-item :label="isProcess ? '流程名称' : '节点名称'">
      <a-input v-model:value="form.name" @change="updateProperty('name')" />
    </a-form-item>
    <a-form-item label="流程分类" v-if="isProcess">
      <a-select v-model:value="form.processCategory" placeholder="请选择流程分类" @change="onCategoryChange" allow-clear>
        <a-select-option value="OA">OA</a-select-option>
        <a-select-option value="supplier">采购-供应商</a-select-option>
        <a-select-option value="财务">财务</a-select-option>
        <a-select-option value="人事">人事</a-select-option>
        <a-select-option value="行政">行政</a-select-option>
      </a-select>
    </a-form-item>
    <a-form-item label="节点描述">
      <a-textarea v-model:value="form.documentation" :rows="2" @change="updateDocumentation" />
    </a-form-item>
  </a-form>
</template>

<script setup lang="ts">
  import { reactive, watch, computed, toRaw } from 'vue';

  const props = defineProps<{ modeler: any; element: any; isEdit?: boolean }>();

  const form = reactive({ id: '', name: '', processCategory: '', documentation: '' });
  const isProcess = computed(() => props.element?.type === 'bpmn:Process');

  watch(() => props.element, (el) => {
    if (!el) return;
    const bo = toRaw(el).businessObject;
    form.id = bo?.id || '';
    form.name = bo?.name || '';
    form.processCategory = bo?.get('flowable:processCategory') || '';
    form.documentation = bo?.documentation?.[0]?.text || '';
  }, { immediate: true });

  function updateProperty(key: string) {
    if (!props.element) return;
    const rawModeler = toRaw(props.modeler);
    const rawElement = toRaw(props.element);
    const attr: any = {};
    attr[key] = (form as any)[key] || null;
    rawModeler?.get('modeling')?.updateProperties(rawElement, attr);
  }

  function onCategoryChange() {
    if (!props.element) return;
    const rawModeler = toRaw(props.modeler);
    const rawElement = toRaw(props.element);
    rawModeler?.get('modeling')?.updateProperties(rawElement, {
      'flowable:processCategory': form.processCategory || null,
    });
  }

  function updateDocumentation() {
    if (!props.element) return;
    const rawModeler = toRaw(props.modeler);
    const rawElement = toRaw(props.element);
    const moddle = rawModeler?.get('moddle');
    if (!moddle) return;
    const doc = moddle.create('bpmn:Documentation', { text: form.documentation });
    rawModeler.get('modeling')?.updateProperties(rawElement, { documentation: [doc] });
  }
</script>
