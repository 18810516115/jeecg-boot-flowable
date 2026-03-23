<template>
  <div class="approval-history">
    <a-timeline v-if="records && records.length > 0">
      <a-timeline-item v-for="(item, index) in records" :key="index">
        <div class="record-header">
          <span class="node-name">{{ item.nodeName }}</span>
          <a-tag :color="actionColorMap[item.action] || 'default'">
            {{ actionLabelMap[item.action] || item.action }}
          </a-tag>
        </div>
        <div class="record-info">
          <span>{{ item.assigneeName }}</span>
          <span v-if="item.startTime" class="record-time">
            {{ item.startTime }}
            <template v-if="item.endTime"> → {{ item.endTime }}</template>
          </span>
        </div>
        <div v-if="item.comment" class="record-comment">{{ item.comment }}</div>
      </a-timeline-item>
    </a-timeline>
    <a-empty v-else description="暂无审批记录" />
  </div>
</template>

<script setup lang="ts">
  interface ApprovalRecord {
    nodeId: string;
    nodeName: string;
    assignee: string;
    assigneeName: string;
    action: string;
    comment: string;
    startTime: string;
    endTime: string;
  }

  defineProps<{
    records: ApprovalRecord[];
  }>();

  const actionColorMap: Record<string, string> = {
    approve: 'green',
    reject: 'red',
    transfer: 'blue',
    delegate: 'orange',
  };

  const actionLabelMap: Record<string, string> = {
    approve: '通过',
    reject: '驳回',
    transfer: '转办',
    delegate: '委派',
  };
</script>

<style scoped>
  .approval-history {
    padding: 16px;
  }

  .record-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 4px;
  }

  .node-name {
    font-weight: 500;
  }

  .record-info {
    color: rgba(0, 0, 0, 0.45);
    font-size: 13px;
    display: flex;
    gap: 12px;
  }

  .record-time {
    color: rgba(0, 0, 0, 0.35);
  }

  .record-comment {
    margin-top: 4px;
    color: rgba(0, 0, 0, 0.65);
    padding: 6px 10px;
    background: #f5f5f5;
    border-radius: 4px;
  }
</style>
