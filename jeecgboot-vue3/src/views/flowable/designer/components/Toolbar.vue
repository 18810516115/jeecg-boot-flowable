<template>
  <div class="bpmn-toolbar">
    <a-space>
      <a-tooltip title="放大">
        <a-button size="small" @click="$emit('zoom-in')">
          <ZoomInOutlined />
        </a-button>
      </a-tooltip>
      <a-tooltip title="缩小">
        <a-button size="small" @click="$emit('zoom-out')">
          <ZoomOutOutlined />
        </a-button>
      </a-tooltip>
      <a-tooltip title="居中">
        <a-button size="small" @click="$emit('fit-viewport')">
          <CompressOutlined />
        </a-button>
      </a-tooltip>
      <a-tooltip title="撤销">
        <a-button size="small" @click="$emit('undo')">
          <UndoOutlined />
        </a-button>
      </a-tooltip>
      <a-tooltip title="重做">
        <a-button size="small" @click="$emit('redo')">
          <RedoOutlined />
        </a-button>
      </a-tooltip>
    </a-space>
    <div class="toolbar-right">
      <a-space>
        <a-button size="small" @click="$emit('view-xml')">
          <EyeOutlined />
          查看xml
        </a-button>
        <a-button size="small" @click="$emit('download-xml')">
          <DownloadOutlined />
          下载xml
        </a-button>
        <a-button size="small" @click="$emit('download-svg')">
          <DownloadOutlined />
          下载svg
        </a-button>
        <a-button type="primary" size="small" @click="$emit('save-model')" :loading="saveLoading">
          保存模型
        </a-button>
        <a-button size="small" danger @click="$emit('close')">
          关闭
        </a-button>
      </a-space>
    </div>
  </div>
</template>

<script setup lang="ts">
  import {
    ZoomInOutlined,
    ZoomOutOutlined,
    CompressOutlined,
    UndoOutlined,
    RedoOutlined,
    EyeOutlined,
    DownloadOutlined,
  } from '@ant-design/icons-vue';

  defineProps<{
    saveLoading?: boolean;
  }>();

  defineEmits<{
    (e: 'zoom-in'): void;
    (e: 'zoom-out'): void;
    (e: 'fit-viewport'): void;
    (e: 'undo'): void;
    (e: 'redo'): void;
    (e: 'view-xml'): void;
    (e: 'download-xml'): void;
    (e: 'download-svg'): void;
    (e: 'save-model'): void;
    (e: 'close'): void;
  }>();
</script>

<style scoped>
  .bpmn-toolbar {
    padding: 8px 12px;
    border-bottom: 1px solid #e8e8e8;
    background: #fafafa;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .bpmn-toolbar :deep(.ant-btn) {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .bpmn-toolbar :deep(.ant-btn .anticon) {
    font-size: 14px;
    line-height: 1;
  }

  .toolbar-right {
    display: flex;
    align-items: center;
  }
</style>
