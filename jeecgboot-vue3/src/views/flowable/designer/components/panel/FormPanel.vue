<template>
  <a-form layout="vertical" :model="form" size="small">
    <a-form-item label="表单Key">
      <a-input v-model:value="form.formKey" placeholder="关联的表单标识" @change="updateFormKey" />
    </a-form-item>
  </a-form>
</template>

<script setup lang="ts">
  import { reactive, watch } from 'vue';

  const props = defineProps<{ modeler: any; element: any }>();
  const form = reactive({ formKey: '' });

  watch(() => props.element, (el) => {
    if (!el) return;
    form.formKey = el.businessObject?.formKey || '';
  }, { immediate: true });

  function updateFormKey() {
    if (!props.element) return;
    if (form.formKey) {
      props.modeler?.get('modeling')?.updateProperties(props.element, { formKey: form.formKey });
    } else {
      delete props.element.businessObject.formKey;
    }
  }
</script>
