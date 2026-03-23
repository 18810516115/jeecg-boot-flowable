<template>
  <div>
    <a-table :data-source="properties" :columns="columns" size="small" :pagination="false" bordered row-key="__index">
      <template #bodyCell="{ column, record, index }">
        <template v-if="column.key === 'action'">
          <a @click="editProp(record, index)">编辑</a>
          <a-divider type="vertical" />
          <a-popconfirm title="确认移除？" @confirm="removeProp(index)">
            <a style="color: #ff4d4f">移除</a>
          </a-popconfirm>
        </template>
      </template>
    </a-table>
    <a-button type="dashed" block size="small" style="margin-top: 8px" @click="addProp">
      <PlusOutlined /> 添加属性
    </a-button>

    <a-modal v-model:open="modalVisible" title="属性配置" @ok="saveProp" width="480px" destroy-on-close>
      <a-form layout="vertical" :model="form" size="small">
        <a-form-item label="属性名" required>
          <a-input v-model:value="form.name" />
        </a-form-item>
        <a-form-item label="属性值" required>
          <a-input v-model:value="form.value" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, watch } from 'vue';
  import { PlusOutlined } from '@ant-design/icons-vue';

  const props = defineProps<{ modeler: any; element: any }>();
  const properties = ref<any[]>([]);
  const modalVisible = ref(false);
  const form = reactive({ name: '', value: '' });
  let editing = -1;

  const columns = [
    { title: '属性名', dataIndex: 'name', key: 'name' },
    { title: '属性值', dataIndex: 'value', key: 'value' },
    { title: '操作', key: 'action', width: 100 },
  ];

  watch(() => props.element, (el) => { if (el) resetList(); }, { immediate: true });

  function resetList() {
    const exts = props.element?.businessObject?.extensionElements?.values || [];
    const propsExt = exts.find((ex: any) => ex.$type === 'flowable:Properties');
    properties.value = (propsExt?.values || []).map((p: any, i: number) => ({ name: p.name, value: p.value, __index: i }));
  }

  function addProp() {
    form.name = ''; form.value = '';
    editing = -1;
    modalVisible.value = true;
  }

  function editProp(record: any, index: number) {
    form.name = record.name; form.value = record.value;
    editing = index;
    modalVisible.value = true;
  }

  function saveProp() {
    const moddle = props.modeler?.get('moddle');
    if (!moddle || !props.element) return;
    const bo = props.element.businessObject;
    const exts = bo.extensionElements?.values || [];
    const others = exts.filter((ex: any) => ex.$type !== 'flowable:Properties');
    const propsExt = exts.find((ex: any) => ex.$type === 'flowable:Properties');
    const list = propsExt?.values ? [...propsExt.values] : [];

    const newProp = moddle.create('flowable:Property', { name: form.name, value: form.value });
    if (editing >= 0) list.splice(editing, 1, newProp); else list.push(newProp);

    const propsObj = moddle.create('flowable:Properties', { values: list });
    const extensions = moddle.create('bpmn:ExtensionElements', { values: [...others, propsObj] });
    props.modeler.get('modeling')?.updateProperties(props.element, { extensionElements: extensions });
    modalVisible.value = false;
    resetList();
  }

  function removeProp(index: number) {
    const moddle = props.modeler?.get('moddle');
    if (!moddle || !props.element) return;
    const bo = props.element.businessObject;
    const exts = bo.extensionElements?.values || [];
    const others = exts.filter((ex: any) => ex.$type !== 'flowable:Properties');
    const propsExt = exts.find((ex: any) => ex.$type === 'flowable:Properties');
    const list = propsExt?.values ? [...propsExt.values] : [];
    list.splice(index, 1);

    const values = list.length > 0 ? [...others, moddle.create('flowable:Properties', { values: list })] : others;
    const extensions = moddle.create('bpmn:ExtensionElements', { values });
    props.modeler.get('modeling')?.updateProperties(props.element, { extensionElements: extensions });
    resetList();
  }
</script>
