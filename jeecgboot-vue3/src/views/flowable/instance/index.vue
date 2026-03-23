<template>
  <div>
    <a-tabs v-model:activeKey="activeTab" @change="handleTabChange">
      <a-tab-pane key="running" tab="运行中">
        <BasicTable @register="registerRunningTable">
          <template #action="{ record }">
            <TableAction :actions="getRunningActions(record)" />
          </template>
        </BasicTable>
      </a-tab-pane>
      <a-tab-pane key="history" tab="已完成">
        <BasicTable @register="registerHistoryTable">
          <template #action="{ record }">
            <TableAction :actions="getHistoryActions(record)" />
          </template>
        </BasicTable>
      </a-tab-pane>
    </a-tabs>

    <a-modal
      v-model:open="detailVisible"
      title="流程详情"
      :width="900"
      :footer="null"
      destroyOnClose
    >
      <a-spin :spinning="detailLoading">
        <FlowViewer
          :bpmnXml="detailData.bpmnXml"
          :finishedNodeIds="detailData.finishedNodeIds"
          :activeNodeIds="detailData.activeNodeIds"
        />
        <ApprovalHistory :records="detailData.approvalHistory" style="margin-top: 16px" />
      </a-spin>
    </a-modal>
  </div>
</template>

<script lang="ts" name="flowable-instance" setup>
  import { ref, reactive } from 'vue';
  import { BasicTable, TableAction } from '/@/components/Table';
  import { useListPage } from '/@/hooks/system/useListPage';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { runningColumns, historyColumns, searchFormSchema } from './instance.data';
  import {
    listInstance,
    listHistory,
    getInstanceDetail,
    suspendInstance,
    activateInstance,
    terminateInstance,
  } from './instance.api';
  import FlowViewer from '../components/FlowViewer.vue';
  import ApprovalHistory from '../components/ApprovalHistory.vue';

  const { createMessage } = useMessage();
  const activeTab = ref('running');

  // Running instances table
  const { tableContext: runningContext } = useListPage({
    designScope: 'flowable-instance-running',
    tableProps: {
      title: '运行中实例',
      api: listInstance,
      columns: runningColumns,
      formConfig: {
        schemas: searchFormSchema,
      },
      actionColumn: {
        width: 240,
      },
    },
  });
  const [registerRunningTable, { reload: reloadRunning }] = runningContext;

  // History instances table
  const { tableContext: historyContext } = useListPage({
    designScope: 'flowable-instance-history',
    tableProps: {
      title: '已完成实例',
      api: listHistory,
      columns: historyColumns,
      formConfig: {
        schemas: searchFormSchema,
      },
      actionColumn: {
        width: 120,
      },
    },
  });
  const [registerHistoryTable, { reload: reloadHistory }] = historyContext;

  // Detail modal state
  const detailVisible = ref(false);
  const detailLoading = ref(false);
  const detailData = reactive({
    bpmnXml: '',
    finishedNodeIds: [] as string[],
    activeNodeIds: [] as string[],
    approvalHistory: [] as any[],
  });

  function handleTabChange(key: string) {
    if (key === 'running') {
      reloadRunning();
    } else {
      reloadHistory();
    }
  }

  /** 查看详情 */
  async function handleDetail(record: Recordable) {
    detailVisible.value = true;
    detailLoading.value = true;
    try {
      const data = await getInstanceDetail(record.id);
      detailData.bpmnXml = data.bpmnXml || '';
      detailData.finishedNodeIds = data.finishedNodeIds || [];
      detailData.activeNodeIds = data.activeNodeIds || [];
      detailData.approvalHistory = data.approvalHistory || [];
    } catch (e: any) {
      createMessage.error('获取详情失败: ' + (e.message || e));
    } finally {
      detailLoading.value = false;
    }
  }

  /** 挂起/激活切换 */
  async function handleToggleSuspend(record: Recordable) {
    if (record.suspended) {
      await activateInstance(record.id);
      createMessage.success('激活成功');
    } else {
      await suspendInstance(record.id);
      createMessage.success('挂起成功');
    }
    reloadRunning();
  }

  /** 终止 */
  async function handleTerminate(record: Recordable) {
    await terminateInstance(record.id, { reason: '管理员终止' });
    createMessage.success('终止成功');
    reloadRunning();
  }

  /** 运行中实例操作栏 */
  function getRunningActions(record: Recordable) {
    return [
      {
        label: '查看详情',
        onClick: handleDetail.bind(null, record),
      },
      {
        label: record.suspended ? '激活' : '挂起',
        onClick: handleToggleSuspend.bind(null, record),
      },
      {
        label: '终止',
        popConfirm: {
          title: '确定终止该流程实例吗？',
          confirm: handleTerminate.bind(null, record),
        },
      },
    ];
  }

  /** 已完成实例操作栏 */
  function getHistoryActions(record: Recordable) {
    return [
      {
        label: '查看详情',
        onClick: handleDetail.bind(null, record),
      },
    ];
  }
</script>
