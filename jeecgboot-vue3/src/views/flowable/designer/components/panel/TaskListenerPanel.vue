<template>
  <div>
    <a-table :data-source="listeners" :columns="columns" size="small" :pagination="false" bordered row-key="__index">
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'action'">
          <a @click="editListener(record, index)">编辑</a>
          <a-divider type="vertical" />
          <a-popconfirm title="确认移除？" @confirm="removeListener(index)">
            <a style="color: #ff4d4f">移除</a>
          </a-popconfirm>
        </template>
      </template>
    </a-table>
    <a-button type="dashed" block size="small" style="margin-top: 8px" @click="addListener">
      <PlusOutlined /> 添加监听器
    </a-button>

    <a-modal v-model:open="modalVisible" :title="editing >= 0 ? '编辑任务监听器' : '添加任务监听器'" @ok="save" width="520px" destroy-on-close>
      <a-form layout="vertical" :model="form" size="small">
        <a-form-item label="事件类型" required>
          <a-select v-model:value="form.event">
            <a-select-option value="create">create (创建)</a-select-option>
            <a-select-option value="assignment">assignment (指派)</a-select-option>
            <a-select-option value="complete">complete (完成)</a-select-option>
            <a-select-option value="delete">delete (删除)</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="监听器类型" required>
          <a-select v-model:value="form.listenerType">
            <a-select-option value="class">Java 类</a-select-option>
            <a-select-option value="expression">表达式</a-select-option>
            <a-select-option value="delegateExpression">代理表达式</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item :label="typeLabel" required>
          <a-input v-model:value="form.value" :placeholder="typePlaceholder" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, watch, computed } from 'vue';
  import { PlusOutlined } from '@ant-design/icons-vue';

  const LISTENER_TYPE = 'flowable:TaskListener';
  const props = defineProps<{ modeler: any; element: any }>();
  const emit = defineEmits<{ (e: 'count', val: number): void }>();

  const listeners = ref<any[]>([]);
  const modalVisible = ref(false);
  const form = reactive({ event: 'create', listenerType: 'class', value: '' });
  let editing = -1;

  const columns = [
    { title: '事件', dataIndex: 'event', key: 'event', width: 70 },
    { title: '类型', dataIndex: 'typeName', key: 'typeName', width: 80 },
    { title: '操作', key: 'action', width: 100 },
  ];

  const typeLabel = computed(() => ({ class: 'Java 类', expression: '表达式', delegateExpression: '代理表达式' }[form.listenerType]));
  const typePlaceholder = computed(() => ({ class: '完整类名', expression: '${myBean.method()}', delegateExpression: '${myDelegate}' }[form.listenerType]));

  watch(() => props.element, (el) => { if (el) resetList(); }, { immediate: true });

  function resetList() {
    const exts = props.element?.businessObject?.extensionElements?.values || [];
    listeners.value = exts.filter((ex: any) => ex.$type === LISTENER_TYPE).map((l: any, i: number) => ({ ...parse(l), __index: i }));
    emit('count', listeners.value.length);
  }

  function parse(l: any) {
    let listenerType = 'class', value = '';
    if (l.class) { listenerType = 'class'; value = l.class; }
    else if (l.expression) { listenerType = 'expression'; value = l.expression; }
    else if (l.delegateExpression) { listenerType = 'delegateExpression'; value = l.delegateExpression; }
    const nameMap: Record<string, string> = { class: 'Java类', expression: '表达式', delegateExpression: '代理表达式' };
    return { event: l.event, listenerType, value, typeName: nameMap[listenerType] };
  }

  function addListener() {
    form.event = 'create'; form.listenerType = 'class'; form.value = '';
    editing = -1;
    modalVisible.value = true;
  }

  function editListener(record: any, index: number) {
    form.event = record.event; form.listenerType = record.listenerType; form.value = record.value;
    editing = index;
    modalVisible.value = true;
  }

  function save() {
    const moddle = props.modeler?.get('moddle');
    if (!moddle || !props.element) return;
    const attrs: any = { event: form.event };
    if (form.listenerType === 'class') attrs.class = form.value;
    else if (form.listenerType === 'expression') attrs.expression = form.value;
    else attrs.delegateExpression = form.value;

    const obj = moddle.create(LISTENER_TYPE, attrs);
    const bo = props.element.businessObject;
    const exts = bo.extensionElements?.values || [];
    const others = exts.filter((ex: any) => ex.$type !== LISTENER_TYPE);
    const current = exts.filter((ex: any) => ex.$type === LISTENER_TYPE);
    if (editing >= 0) current.splice(editing, 1, obj); else current.push(obj);

    const extensions = moddle.create('bpmn:ExtensionElements', { values: [...others, ...current] });
    props.modeler.get('modeling')?.updateProperties(props.element, { extensionElements: extensions });
    modalVisible.value = false;
    resetList();
  }

  function removeListener(index: number) {
    const moddle = props.modeler?.get('moddle');
    if (!moddle || !props.element) return;
    const bo = props.element.businessObject;
    const exts = bo.extensionElements?.values || [];
    const others = exts.filter((ex: any) => ex.$type !== LISTENER_TYPE);
    const current = exts.filter((ex: any) => ex.$type === LISTENER_TYPE);
    current.splice(index, 1);
    const extensions = moddle.create('bpmn:ExtensionElements', { values: [...others, ...current] });
    props.modeler.get('modeling')?.updateProperties(props.element, { extensionElements: extensions });
    resetList();
  }
</script>
