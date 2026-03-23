<template>
  <div class="property-panel">
    <a-collapse v-model:activeKey="activeKey" v-if="elementId">
      <a-collapse-panel key="common" header="常规信息">
        <CommonPanel :modeler="modeler" :element="currentElement" :is-edit="props.isEdit" />
      </a-collapse-panel>

      <a-collapse-panel key="task" header="任务配置" v-if="isTask">
        <TaskPanel :modeler="modeler" :element="currentElement" />
      </a-collapse-panel>

      <a-collapse-panel key="form" header="表单配置" v-if="isUserTask || isStartEvent">
        <FormPanel :modeler="modeler" :element="currentElement" />
      </a-collapse-panel>

      <a-collapse-panel key="executionListener">
        <template #header>
          执行监听器
          <a-badge v-if="executionListenerCount" :count="executionListenerCount"
            :number-style="{ backgroundColor: '#1890ff', marginLeft: '6px' }" />
        </template>
        <ExecutionListenerPanel :modeler="modeler" :element="currentElement" @count="executionListenerCount = $event" />
      </a-collapse-panel>

      <a-collapse-panel key="taskListener" v-if="isUserTask">
        <template #header>
          任务监听器
          <a-badge v-if="taskListenerCount" :count="taskListenerCount"
            :number-style="{ backgroundColor: '#1890ff', marginLeft: '6px' }" />
        </template>
        <TaskListenerPanel :modeler="modeler" :element="currentElement" @count="taskListenerCount = $event" />
      </a-collapse-panel>

      <a-collapse-panel key="multiInstance" header="多实例" v-if="isTask">
        <MultiInstancePanel :modeler="modeler" :element="currentElement" />
      </a-collapse-panel>

      <a-collapse-panel key="condition" header="流转条件" v-if="isSequenceFlow">
        <ConditionPanel :modeler="modeler" :element="currentElement" />
      </a-collapse-panel>

      <a-collapse-panel key="properties" header="扩展属性">
        <PropertiesPanel :modeler="modeler" :element="currentElement" />
      </a-collapse-panel>
    </a-collapse>

    <a-empty v-else description="请选择流程元素" />
  </div>
</template>

<script setup lang="ts">
  import { ref, watch, computed } from 'vue';
  import CommonPanel from './panel/CommonPanel.vue';
  import TaskPanel from './panel/TaskPanel.vue';
  import FormPanel from './panel/FormPanel.vue';
  import ExecutionListenerPanel from './panel/ExecutionListenerPanel.vue';
  import TaskListenerPanel from './panel/TaskListenerPanel.vue';
  import MultiInstancePanel from './panel/MultiInstancePanel.vue';
  import ConditionPanel from './panel/ConditionPanel.vue';
  import PropertiesPanel from './panel/PropertiesPanel.vue';

  const props = defineProps<{ modeler: any; isEdit?: boolean }>();

  const activeKey = ref(['common']);
  const elementId = ref('');
  const elementType = ref('');
  const currentElement = ref<any>(null);
  const executionListenerCount = ref(0);
  const taskListenerCount = ref(0);

  const isUserTask = computed(() => currentElement.value?.type === 'bpmn:UserTask');
  const isStartEvent = computed(() => currentElement.value?.type === 'bpmn:StartEvent');
  const isTask = computed(() => elementType.value.includes('Task'));
  const isSequenceFlow = computed(() => currentElement.value?.type === 'bpmn:SequenceFlow');

  watch(
    () => props.modeler,
    (modeler) => {
      if (!modeler) return;
      initFormOnChanged(null);
      modeler.on('import.done', () => initFormOnChanged(null));
      modeler.on('selection.changed', ({ newSelection }: any) => {
        initFormOnChanged(newSelection[0] || null);
      });
      modeler.on('element.changed', ({ element }: any) => {
        if (element && element.id === elementId.value) {
          initFormOnChanged(element);
        }
      });
    },
    { immediate: true },
  );

  function initFormOnChanged(element: any) {
    if (!props.modeler) return;
    let el = element;
    if (!el) {
      const registry = props.modeler.get('elementRegistry');
      el = registry.find((e: any) => e.type === 'bpmn:Process')
        || registry.find((e: any) => e.type === 'bpmn:Collaboration');
    }
    if (!el) return;

    currentElement.value = el;
    elementId.value = el.id;
    elementType.value = (el.type?.split(':')[1]) || '';
    activeKey.value = ['common'];
  }
</script>

<style scoped>
  .property-panel {
    padding: 12px;
    height: 100%;
    overflow-y: auto;
    background: #fff;
  }

  .property-panel :deep(.ant-collapse-header) {
    padding: 8px 12px !important;
    font-size: 13px;
    font-weight: 500;
  }

  .property-panel :deep(.ant-collapse-content-box) {
    padding: 12px !important;
  }

  .property-panel :deep(.ant-form-item) {
    margin-bottom: 12px;
  }

  .property-panel :deep(.ant-form-item-label > label) {
    font-size: 12px;
    color: #666;
  }

  .property-panel :deep(.ant-table) {
    font-size: 12px;
  }

  .property-panel :deep(.ant-badge) {
    vertical-align: middle;
  }
</style>
