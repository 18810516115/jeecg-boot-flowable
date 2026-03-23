<template>
  <BasicTable @register="registerTable" :rowSelection="rowSelection">
    <template #tableTitle>
      <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleCreate">新建流程</a-button>
    </template>
    <template #action="{ record }">
      <TableAction :actions="getTableAction(record)" />
    </template>
  </BasicTable>

  <!-- 流程设计器 Modal -->
  <a-modal
    v-model:visible="designerModalVisible"
    title="流程设计器"
    :footer="null"
    :destroyOnClose="true"
    wrapClassName="designer-fullscreen-modal"
    @cancel="handleModalClose"
  >
    <div class="designer-modal-content">
      <BpmnDesigner ref="designerRef" :is-edit="!!currentDefinitionId" @close="handleModalClose()" />
    </div>
  </a-modal>
</template>

<script lang="ts" name="flowable-definition" setup>
  import { ref, nextTick } from 'vue';
  import { BasicTable, TableAction } from '/@/components/Table';
  import { useListPage } from '/@/hooks/system/useListPage';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { columns, searchFormSchema } from './definition.data';
  import { listDefinition, suspendDefinition, activateDefinition, deleteDefinition, getBpmnXml } from './definition.api';
  import BpmnDesigner from '../designer/BpmnDesigner.vue';

  const { createMessage } = useMessage();

  const { tableContext } = useListPage({
    designScope: 'flowable-definition',
    tableProps: {
      title: '流程定义管理',
      api: listDefinition,
      columns: columns,
      formConfig: {
        schemas: searchFormSchema,
      },
      actionColumn: {
        width: 240,
      },
    },
  });

  const [registerTable, { reload }, { rowSelection, selectedRowKeys }] = tableContext;

  // 设计器 Modal 相关状态
  const designerModalVisible = ref(false);
  const designerRef = ref<InstanceType<typeof BpmnDesigner>>();
  const loading = ref(false);
  const currentDefinitionId = ref<string>(''); // 当前编辑的流程定义ID

  const DEFAULT_BPMN_XML = `<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
  xmlns:dc="http://www.omg.org/spec/DD/20100524/DC"
  targetNamespace="http://bpmn.io/schema/bpmn"
  id="Definitions_1">
  <process id="Process_1" isExecutable="true">
    <startEvent id="StartEvent_1" />
  </process>
  <bpmndi:BPMNDiagram id="BPMNDiagram_1">
    <bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="Process_1">
      <bpmndi:BPMNShape id="_BPMNShape_StartEvent_1" bpmnElement="StartEvent_1">
        <dc:Bounds x="180" y="160" width="36" height="36" />
      </bpmndi:BPMNShape>
    </bpmndi:BPMNPlane>
  </bpmndi:BPMNDiagram>
</definitions>`;

  /** 新建流程 - 打开设计器 Modal */
  async function handleCreate() {
    currentDefinitionId.value = '';
    designerModalVisible.value = true;
    await nextTick();
    await loadBlankProcess();
  }

  /** 编辑流程 - 打开设计器 Modal 并加载已有流程 */
  async function handleEdit(record: Recordable) {
    currentDefinitionId.value = record.id;
    designerModalVisible.value = true;
    await nextTick();
    await loadExistingProcess(record.id);
  }

  /** 加载已有流程 */
  async function loadExistingProcess(definitionId: string) {
    try {
      loading.value = true;
      const xml = await getBpmnXml(definitionId);
      if (xml) {
        await designerRef.value?.importXML(xml);
      }
    } catch (e: any) {
      createMessage.error('加载流程定义失败: ' + (e.message || e));
    } finally {
      loading.value = false;
    }
  }

  /** 加载空白流程 */
  async function loadBlankProcess() {
    try {
      loading.value = true;
      await designerRef.value?.importXML(DEFAULT_BPMN_XML);
    } catch (e: any) {
      createMessage.error('初始化设计器失败');
    } finally {
      loading.value = false;
    }
  }

  /** 关闭 Modal */
  function handleModalClose() {
    currentDefinitionId.value = '';
    designerModalVisible.value = false
    reload();
  }



  /** 挂起/激活切换 */
  async function handleToggleSuspend(record: Recordable) {
    if (record.suspensionState) {
      await activateDefinition(record.id);
      createMessage.success('激活成功');
    } else {
      await suspendDefinition(record.id);
      createMessage.success('挂起成功');
    }
    reload();
  }

  /** 删除 */
  async function handleDelete(record: Recordable) {
    await deleteDefinition(record.deploymentId);
    createMessage.success('删除成功');
    reload();
  }

  /** 操作栏 */
  function getTableAction(record: Recordable) {
    return [
      {
        label: '编辑',
        onClick: handleEdit.bind(null, record),
      },
      {
        label: record.suspensionState ? '激活' : '挂起',
        onClick: handleToggleSuspend.bind(null, record),
      },
      {
        label: '删除',
        popConfirm: {
          title: '确定删除该流程定义吗？',
          confirm: handleDelete.bind(null, record),
        },
      },
    ];
  }
</script>

<style scoped>
  .designer-modal-content {
    height: calc(100vh - 60px);
    display: flex;
    flex-direction: column;
  }
</style>

<style>
  /* 全屏弹窗样式 - 需要全局作用域 */
  .designer-fullscreen-modal .ant-modal {
    width: 100% !important;
    max-width: 100%;
    top: 0;
    padding-bottom: 0;
  }

  .designer-fullscreen-modal .ant-modal-content {
    height: 100vh;
    border-radius: 0;
    display: flex;
    flex-direction: column;
  }

  .designer-fullscreen-modal .ant-modal-body {
    flex: 1;
    overflow: hidden;
    padding: 0 24px 24px;
  }
</style>
