<template>
  <div v-show="visible" class="bpmn-element-panel">
    <div class="panel-header">
      <span class="panel-title">组件库</span>
      <a-button type="text" size="small" @click="onClose">
        <CloseOutlined />
      </a-button>
    </div>
    <div class="panel-content">
      <!-- 事件分类 -->
      <div class="element-category">
        <div class="category-title">事件</div>
        <div class="element-list">
          <div
            v-for="item in eventElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 网关分类 -->
      <div class="element-category">
        <div class="category-title">网关</div>
        <div class="element-list">
          <div
            v-for="item in gatewayElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 任务分类 -->
      <div class="element-category">
        <div class="category-title">任务</div>
        <div class="element-list">
          <div
            v-for="item in taskElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 子流程分类 -->
      <div class="element-category">
        <div class="category-title">子流程</div>
        <div class="element-list">
          <div
            v-for="item in subprocessElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 数据分类 -->
      <div class="element-category">
        <div class="category-title">数据</div>
        <div class="element-list">
          <div
            v-for="item in dataElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 泳道分类 -->
      <div class="element-category">
        <div class="category-title">泳道</div>
        <div class="element-list">
          <div
            v-for="item in poolElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
      <!-- 工件分类 -->
      <div class="element-category">
        <div class="category-title">工件</div>
        <div class="element-list">
          <div
            v-for="item in artifactElements"
            :key="item.key"
            class="element-item"
            draggable="true"
            @dragstart="handleDragStart($event, item.type, item.options)"
            @click="handleClick(item.type, item.options)"
          >
            <span :class="item.icon"></span>
            <span class="element-name">{{ item.name }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { CloseOutlined } from '@ant-design/icons-vue';

  // 元素配置接口
  interface ElementConfig {
    key: string;
    type: string;
    icon: string;
    name: string;
    options?: Record<string, any>;
  }

  defineProps<{
    visible: boolean;
  }>();

  const emit = defineEmits<{
    (e: 'close'): void;
    (e: 'dragstart', event: DragEvent, type: string, options?: any): void;
    (e: 'click', type: string, options?: any): void;
  }>();

  // 事件元素
  const eventElements: ElementConfig[] = [
    { key: 'start', type: 'bpmn:StartEvent', icon: 'bpmn-icon-start-event-none', name: '开始事件' },
    { key: 'timer-start', type: 'bpmn:StartEvent', icon: 'bpmn-icon-start-event-timer', name: '定时开始', options: { eventDefinitionType: 'bpmn:TimerEventDefinition' } },
    { key: 'message-start', type: 'bpmn:StartEvent', icon: 'bpmn-icon-start-event-message', name: '消息开始', options: { eventDefinitionType: 'bpmn:MessageEventDefinition' } },
    { key: 'intermediate-throw', type: 'bpmn:IntermediateThrowEvent', icon: 'bpmn-icon-intermediate-event-none', name: '中间抛出' },
    { key: 'intermediate-catch', type: 'bpmn:IntermediateCatchEvent', icon: 'bpmn-icon-intermediate-event-catch-none', name: '中间捕获' },
    { key: 'end', type: 'bpmn:EndEvent', icon: 'bpmn-icon-end-event-none', name: '结束事件' },
  ];

  // 网关元素
  const gatewayElements: ElementConfig[] = [
    { key: 'exclusive', type: 'bpmn:ExclusiveGateway', icon: 'bpmn-icon-gateway-xor', name: '互斥网关' },
    { key: 'parallel', type: 'bpmn:ParallelGateway', icon: 'bpmn-icon-gateway-parallel', name: '并行网关' },
    { key: 'inclusive', type: 'bpmn:InclusiveGateway', icon: 'bpmn-icon-gateway-or', name: '包容网关' },
    { key: 'event-based', type: 'bpmn:EventBasedGateway', icon: 'bpmn-icon-gateway-eventbased', name: '事件网关' },
  ];

  // 任务元素
  const taskElements: ElementConfig[] = [
    { key: 'task', type: 'bpmn:Task', icon: 'bpmn-icon-task', name: '普通任务' },
    { key: 'user', type: 'bpmn:UserTask', icon: 'bpmn-icon-user-task', name: '用户任务' },
    { key: 'service', type: 'bpmn:ServiceTask', icon: 'bpmn-icon-service-task', name: '服务任务' },
    { key: 'script', type: 'bpmn:ScriptTask', icon: 'bpmn-icon-script-task', name: '脚本任务' },
    { key: 'business-rule', type: 'bpmn:BusinessRuleTask', icon: 'bpmn-icon-business-rule-task', name: '业务规则' },
    { key: 'send', type: 'bpmn:SendTask', icon: 'bpmn-icon-send-task', name: '发送任务' },
    { key: 'receive', type: 'bpmn:ReceiveTask', icon: 'bpmn-icon-receive-task', name: '接收任务' },
    { key: 'manual', type: 'bpmn:ManualTask', icon: 'bpmn-icon-manual-task', name: '手动任务' },
  ];

  // 子流程元素
  const subprocessElements: ElementConfig[] = [
    { key: 'sub-collapsed', type: 'bpmn:SubProcess', icon: 'bpmn-icon-subprocess-collapsed', name: '子流程(折叠)', options: { isExpanded: false } },
    { key: 'sub-expanded', type: 'bpmn:SubProcess', icon: 'bpmn-icon-subprocess-expanded', name: '子流程(展开)', options: { isExpanded: true } },
    { key: 'call-activity', type: 'bpmn:CallActivity', icon: 'bpmn-icon-call-activity', name: '调用活动' },
  ];

  // 数据元素
  const dataElements: ElementConfig[] = [
    { key: 'data-object', type: 'bpmn:DataObjectReference', icon: 'bpmn-icon-data-object', name: '数据对象' },
    { key: 'data-store', type: 'bpmn:DataStoreReference', icon: 'bpmn-icon-data-store', name: '数据存储' },
  ];

  // 泳道元素
  const poolElements: ElementConfig[] = [
    { key: 'pool', type: 'bpmn:Participant', icon: 'bpmn-icon-participant', name: '泳池/泳道' },
  ];

  // 工件元素
  const artifactElements: ElementConfig[] = [
    { key: 'group', type: 'bpmn:Group', icon: 'bpmn-icon-group', name: '分组' },
  ];

  function handleDragStart(event: DragEvent, type: string, options?: any) {
    emit('dragstart', event, type, options);
  }

  function handleClick(type: string, options?: any) {
    emit('click', type, options);
  }

  function onClose() {
    emit('close');
  }
</script>

<style scoped>
  .bpmn-element-panel {
    width: 200px;
    background: #fff;
    border-right: 1px solid #e8e8e8;
    display: flex;
    flex-direction: column;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
    position: absolute;
    left:40px;
    z-index: 10;
  }

  .panel-header {
    padding: 12px 16px;
    border-bottom: 1px solid #e8e8e8;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .panel-title {
    font-weight: 500;
    font-size: 14px;
  }

  .panel-content {
    flex: 1;
    overflow-y: auto;
    padding: 8px 0;
  }

  .element-category {
    margin-bottom: 8px;
  }

  .category-title {
    padding: 8px 16px;
    font-size: 12px;
    color: #999;
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 0.5px;
  }

  .element-list {
    padding: 0 8px;
  }

  .element-item {
    display: flex;
    align-items: center;
    padding: 8px 12px;
    cursor: pointer;
    border-radius: 4px;
    transition: all 0.2s;
    margin-bottom: 2px;
  }

  .element-item:hover {
    background: #e6f7ff;
  }

  .element-item span:first-child {
    font-size: 20px;
    margin-right: 12px;
    color: #666;
  }

  .element-item:hover span:first-child {
    color: #1890ff;
  }

  .element-name {
    font-size: 13px;
    color: #333;
  }

  .element-item:hover .element-name {
    color: #1890ff;
  }
</style>
