import { BasicColumn } from '/@/components/Table';
import { FormSchema } from '/@/components/Table';
import { h } from 'vue';
import { Tag } from 'ant-design-vue';

/** 运行中实例列表列 */
export const runningColumns: BasicColumn[] = [
  {
    title: '流程名称',
    dataIndex: 'processDefinitionName',
    width: 200,
  },
  {
    title: '流程Key',
    dataIndex: 'processDefinitionKey',
    width: 180,
  },
  {
    title: '发起人',
    dataIndex: 'startUserId',
    width: 120,
  },
  {
    title: '发起时间',
    dataIndex: 'startTime',
    width: 180,
  },
  {
    title: '当前节点',
    dataIndex: 'currentNode',
    width: 160,
  },
  {
    title: '状态',
    dataIndex: 'suspended',
    width: 100,
    customRender: ({ text }) => {
      const isSuspended = text === true || text === 'true';
      const color = isSuspended ? 'red' : 'green';
      const label = isSuspended ? '挂起' : '运行中';
      return h(Tag, { color }, () => label);
    },
  },
];

/** 已完成实例列表列 */
export const historyColumns: BasicColumn[] = [
  {
    title: '流程名称',
    dataIndex: 'processName',
    width: 200,
  },
  {
    title: '流程Key',
    dataIndex: 'processKey',
    width: 180,
  },
  {
    title: '发起人',
    dataIndex: 'startUser',
    width: 120,
  },
  {
    title: '开始时间',
    dataIndex: 'startTime',
    width: 180,
  },
  {
    title: '结束时间',
    dataIndex: 'endTime',
    width: 180,
  },
  {
    title: '耗时',
    dataIndex: 'duration',
    width: 120,
  },
];

/** 搜索表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'processName',
    label: '流程名称',
    component: 'Input',
    colProps: { span: 6 },
  },
];
