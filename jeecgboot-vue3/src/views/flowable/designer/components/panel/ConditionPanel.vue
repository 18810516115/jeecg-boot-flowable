<template>
  <a-form layout="vertical" :model="form" size="small">
    <a-form-item label="流转类型">
      <a-select v-model:value="form.type" @change="updateFlowType">
        <a-select-option value="normal">普通流转路径</a-select-option>
        <a-select-option value="default">默认流转路径</a-select-option>
        <a-select-option value="condition">条件流转路径</a-select-option>
      </a-select>
    </a-form-item>
    <a-form-item label="条件表达式" v-if="form.type === 'condition'">
      <a-input v-model:value="form.expression" placeholder="如: ${amount > 1000}" @change="updateFlowCondition" />
    </a-form-item>
  </a-form>
</template>

<script setup lang="ts">
  import { reactive, watch } from 'vue';

  const props = defineProps<{ modeler: any; element: any }>();
  const form = reactive({ type: 'normal', expression: '' });

  watch(() => props.element, (el) => {
    if (!el || el.type !== 'bpmn:SequenceFlow') return;
    const bo = el.businessObject;
    const sourceRef = bo.sourceRef;
    if (sourceRef?.default?.id === el.id) {
      form.type = 'default';
      form.expression = '';
    } else if (!bo.conditionExpression) {
      form.type = 'normal';
      form.expression = '';
    } else {
      form.type = 'condition';
      form.expression = bo.conditionExpression.body || '';
    }
  }, { immediate: true });

  function updateFlowType(type: string) {
    const moddle = props.modeler?.get('moddle');
    const modeling = props.modeler?.get('modeling');
    if (!moddle || !modeling || !props.element) return;

    if (type === 'condition') {
      modeling.updateProperties(props.element, { conditionExpression: moddle.create('bpmn:FormalExpression') });
      return;
    }
    if (type === 'default') {
      modeling.updateProperties(props.element, { conditionExpression: null });
      modeling.updateProperties(props.element.source, { default: props.element });
      form.expression = '';
      return;
    }
    const sourceRef = props.element.businessObject.sourceRef;
    if (sourceRef?.default?.id === props.element.id) {
      modeling.updateProperties(props.element.source, { default: null });
    }
    modeling.updateProperties(props.element, { conditionExpression: null });
    form.expression = '';
  }

  function updateFlowCondition() {
    const moddle = props.modeler?.get('moddle');
    if (!moddle || !props.element) return;
    const condition = moddle.create('bpmn:FormalExpression', { body: form.expression });
    props.modeler.get('modeling')?.updateProperties(props.element, { conditionExpression: condition });
  }
</script>
