<template>
  <a-form layout="vertical" :model="form" size="small">
    <a-form-item label="用户类型" v-if="isUserTask">
      <a-select v-model:value="form.userType" @change="onUserTypeChange">
        <a-select-option value="assignee">指定人员</a-select-option>
        <a-select-option value="candidateUsers">候选人员</a-select-option>
        <a-select-option value="candidateGroups">候选角色</a-select-option>
      </a-select>
    </a-form-item>
    <a-form-item label="指定人员" v-if="isUserTask && form.userType === 'assignee'">
      <a-input v-model:value="form.assignee" placeholder="输入审批人用户名或表达式" @change="updateProp('assignee')" />
    </a-form-item>
    <a-form-item label="候选人员" v-if="isUserTask && form.userType === 'candidateUsers'">
      <a-input v-model:value="form.candidateUsers" placeholder="多个用逗号分隔" @change="updateProp('candidateUsers')" />
    </a-form-item>
    <a-form-item label="候选角色" v-if="isUserTask && form.userType === 'candidateGroups'">
      <a-input v-model:value="form.candidateGroups" placeholder="多个用逗号分隔" @change="updateProp('candidateGroups')" />
    </a-form-item>
    <a-form-item label="优先级" v-if="isUserTask">
      <a-input v-model:value="form.priority" @change="updateProp('priority')" />
    </a-form-item>
    <a-form-item label="到期时间" v-if="isUserTask">
      <a-input v-model:value="form.dueDate" placeholder="如: ${dueDate} 或 2025-12-31T23:59:59" @change="updateProp('dueDate')" />
    </a-form-item>
    <a-form-item label="异步">
      <a-switch v-model:checked="form.async" checked-children="是" un-checked-children="否" @change="updateProp('async')" />
    </a-form-item>
  </a-form>
</template>

<script setup lang="ts">
  import { reactive, watch, computed } from 'vue';

  const props = defineProps<{ modeler: any; element: any }>();
  const isUserTask = computed(() => props.element?.type === 'bpmn:UserTask');

  const form = reactive({
    userType: 'assignee', assignee: '', candidateUsers: '', candidateGroups: '',
    priority: '', dueDate: '', async: false,
  });

  watch(() => props.element, (el) => {
    if (!el) return;
    const bo = el.businessObject;
    form.userType = bo?.userType || 'assignee';
    form.assignee = bo?.assignee || '';
    form.candidateUsers = bo?.candidateUsers || '';
    form.candidateGroups = bo?.candidateGroups || '';
    form.priority = bo?.priority || '';
    form.dueDate = bo?.dueDate || '';
    form.async = !!bo?.async;
  }, { immediate: true });

  function onUserTypeChange() {
    form.assignee = '';
    form.candidateUsers = '';
    form.candidateGroups = '';
    if (!props.element) return;
    const bo = props.element.businessObject;
    delete bo.assignee;
    delete bo.candidateUsers;
    delete bo.candidateGroups;
    updateProp('userType');
  }

  function updateProp(key: string) {
    if (!props.element) return;
    const attr: any = {};
    attr[key] = (form as any)[key] ?? '';
    props.modeler?.get('modeling')?.updateProperties(props.element, attr);
  }
</script>
