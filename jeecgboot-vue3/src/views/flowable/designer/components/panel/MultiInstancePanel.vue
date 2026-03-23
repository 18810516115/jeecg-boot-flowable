<template>
  <a-form layout="vertical" :model="form" size="small">
    <a-form-item label="回路特性">
      <a-select v-model:value="form.loopType" @change="changeLoopType">
        <a-select-option value="Null">无</a-select-option>
        <a-select-option value="ParallelMultiInstance">并行多重事件</a-select-option>
        <a-select-option value="SequentialMultiInstance">时序多重事件</a-select-option>
        <a-select-option value="StandardLoop">循环事件</a-select-option>
      </a-select>
    </a-form-item>
    <template v-if="form.loopType === 'ParallelMultiInstance' || form.loopType === 'SequentialMultiInstance'">
      <a-form-item label="集合 (collection)">
        <a-input v-model:value="form.collection" @change="updateLoopBase" />
      </a-form-item>
      <a-form-item label="元素变量 (elementVariable)">
        <a-input v-model:value="form.elementVariable" @change="updateLoopBase" />
      </a-form-item>
      <a-form-item label="循环基数 (loopCardinality)">
        <a-input v-model:value="form.loopCardinality" @change="updateLoopCardinality" />
      </a-form-item>
      <a-form-item label="完成条件 (completionCondition)">
        <a-input v-model:value="form.completionCondition" @change="updateLoopCondition" />
      </a-form-item>
    </template>
  </a-form>
</template>

<script setup lang="ts">
  import { reactive, watch } from 'vue';

  const props = defineProps<{ modeler: any; element: any }>();
  const form = reactive({ loopType: 'Null', collection: '', elementVariable: '', loopCardinality: '', completionCondition: '' });
  let multiLoopInstance: any = null;

  watch(() => props.element, (el) => {
    if (!el) return;
    const bo = el.businessObject;
    if (!bo.loopCharacteristics) {
      form.loopType = 'Null';
      form.collection = ''; form.elementVariable = ''; form.loopCardinality = ''; form.completionCondition = '';
      multiLoopInstance = null;
      return;
    }
    if (bo.loopCharacteristics.$type === 'bpmn:StandardLoopCharacteristics') {
      form.loopType = 'StandardLoop';
      multiLoopInstance = null;
      return;
    }
    form.loopType = bo.loopCharacteristics.isSequential ? 'SequentialMultiInstance' : 'ParallelMultiInstance';
    form.collection = bo.loopCharacteristics.collection || '';
    form.elementVariable = bo.loopCharacteristics.elementVariable || '';
    form.loopCardinality = bo.loopCharacteristics.loopCardinality?.body || '';
    form.completionCondition = bo.loopCharacteristics.completionCondition?.body || '';
    multiLoopInstance = bo.loopCharacteristics;
  }, { immediate: true });

  function getModdle() { return props.modeler?.get('moddle'); }
  function getModeling() { return props.modeler?.get('modeling'); }

  function changeLoopType(type: string) {
    const moddle = getModdle(), modeling = getModeling();
    if (!moddle || !modeling || !props.element) return;
    if (type === 'Null') { modeling.updateProperties(props.element, { loopCharacteristics: null }); multiLoopInstance = null; return; }
    if (type === 'StandardLoop') { modeling.updateProperties(props.element, { loopCharacteristics: moddle.create('bpmn:StandardLoopCharacteristics') }); multiLoopInstance = null; return; }
    multiLoopInstance = moddle.create('bpmn:MultiInstanceLoopCharacteristics', { isSequential: type === 'SequentialMultiInstance' });
    modeling.updateProperties(props.element, { loopCharacteristics: multiLoopInstance });
  }

  function updateLoopBase() {
    if (!multiLoopInstance) return;
    getModeling()?.updateModdleProperties(props.element, multiLoopInstance, {
      collection: form.collection || null, elementVariable: form.elementVariable || null,
    });
  }

  function updateLoopCardinality() {
    if (!multiLoopInstance) return;
    const moddle = getModdle();
    const val = form.loopCardinality;
    getModeling()?.updateModdleProperties(props.element, multiLoopInstance, {
      loopCardinality: val ? moddle.create('bpmn:FormalExpression', { body: val }) : null,
    });
  }

  function updateLoopCondition() {
    if (!multiLoopInstance) return;
    const moddle = getModdle();
    const val = form.completionCondition;
    getModeling()?.updateModdleProperties(props.element, multiLoopInstance, {
      completionCondition: val ? moddle.create('bpmn:FormalExpression', { body: val }) : null,
    });
  }
</script>
