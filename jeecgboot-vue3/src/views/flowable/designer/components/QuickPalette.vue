<template>
  <div class="bpmn-quick-palette">
    <!-- 工具区 -->
    <div class="quick-tools">
      <a-tooltip title="手型工具" placement="right">
        <div class="palette-item" @click="setHandTool">
          <span class="bpmn-icon-hand-tool"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="套索工具" placement="right">
        <div class="palette-item" @click="setLassoTool">
          <span class="bpmn-icon-lasso-tool"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="空间工具" placement="right">
        <div class="palette-item" @click="setSpaceTool">
          <span class="bpmn-icon-space-tool"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="连接工具" placement="right">
        <div class="palette-item" @click="setConnectTool">
          <span class="bpmn-icon-connection-multi"></span>
        </div>
      </a-tooltip>
    </div>
    <!-- 常用元素 -->
    <div class="quick-elements">
      <a-tooltip title="开始事件" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:StartEvent')"
          @click="handleClick('bpmn:StartEvent')"
        >
          <span class="bpmn-icon-start-event-none"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="结束事件" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:EndEvent')"
          @click="handleClick('bpmn:EndEvent')"
        >
          <span class="bpmn-icon-end-event-none"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="用户任务" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:UserTask')"
          @click="handleClick('bpmn:UserTask')"
        >
          <span class="bpmn-icon-user-task"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="服务任务" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:ServiceTask')"
          @click="handleClick('bpmn:ServiceTask')"
        >
          <span class="bpmn-icon-service-task"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="网关" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:ExclusiveGateway')"
          @click="handleClick('bpmn:ExclusiveGateway')"
        >
          <span class="bpmn-icon-gateway-none"></span>
        </div>
      </a-tooltip>
      <a-tooltip title="子流程" placement="right">
        <div
          class="palette-item"
          draggable="true"
          @dragstart="handleDragStart($event, 'bpmn:SubProcess', { isExpanded: true })"
          @click="handleClick('bpmn:SubProcess', { isExpanded: true })"
        >
          <span class="bpmn-icon-subprocess-expanded"></span>
        </div>
      </a-tooltip>
    </div>
    <!-- 更多按钮 -->
    <div class="more-button">
      <a-tooltip title="更多组件" placement="right">
        <div class="palette-item more" @click="togglePanel">
          <MoreOutlined />
        </div>
      </a-tooltip>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { MoreOutlined } from '@ant-design/icons-vue';

  const emit = defineEmits<{
    (e: 'dragstart', event: DragEvent, type: string, options?: any): void;
    (e: 'click', type: string, options?: any): void;
    (e: 'toggle-panel'): void;
    (e: 'set-tool', tool: string): void;
  }>();

  function handleDragStart(event: DragEvent, type: string, options?: any) {
    emit('dragstart', event, type, options);
  }

  function handleClick(type: string, options?: any) {
    emit('click', type, options);
  }

  function togglePanel() {
    emit('toggle-panel');
  }

  function setHandTool() {
    emit('set-tool', 'hand');
  }

  function setLassoTool() {
    emit('set-tool', 'lasso');
  }

  function setSpaceTool() {
    emit('set-tool', 'space');
  }

  function setConnectTool() {
    emit('set-tool', 'connect');
  }
</script>

<style scoped>
  .bpmn-quick-palette {
    width: 40px;
    background: #f5f5f5;
    border-right: 1px solid #e8e8e8;
    display: flex;
    flex-direction: column;
    padding: 8px 0;
  }

  .quick-tools {
    border-bottom: 1px solid #e8e8e8;
    padding-bottom: 8px;
    margin-bottom: 8px;
  }

  .quick-elements {
    flex: 1;
  }

  .palette-item {
    width: 32px;
    height: 32px;
    margin: 0 auto 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 4px;
    transition: all 0.2s;
  }

  .palette-item:hover {
    background: #e6f7ff;
  }

  .palette-item span {
    font-size: 20px;
    color: #666;
  }

  .palette-item.more {
    font-size: 18px;
    color: #666;
  }
</style>
