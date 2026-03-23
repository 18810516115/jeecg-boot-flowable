import { BasicColumn } from '/@/components/Table';
import { FormSchema } from '/@/components/Table';
import { h } from 'vue';
import { Tag } from 'ant-design-vue';

export const columns: BasicColumn[] = [
  {
    title: '流程ID',
    dataIndex: 'id',
    width: 200,
  },  
  {
    title: '流程名称',
    dataIndex: 'name',
    width: 200,
  },
  {
    title: '流程Key',
    dataIndex: 'key',
    width: 180,
  },
  {
    title: '版本号',
    dataIndex: 'version',
    width: 80,
    customRender: ({ text }) => {
      return h(Tag, { color: 'blue' }, () => `V${text}`);
    },
  },
  {
    title: '部署时间',
    dataIndex: 'deploymentTime',
    width: 180,
  },
  {
    title: '状态',
    dataIndex: 'suspended',
    width: 100,
    customRender: ({ text }) => {
      const isSuspended = text === true || text === 'true';
      const color = isSuspended ? 'red' : 'green';
      const label = isSuspended ? '挂起' : '激活';
      return h(Tag, { color }, () => label);
    },
  },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'name',
    label: '流程名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'category',
    label: '流程分类',
    component: 'Input',
    colProps: { span: 6 },
  },
];
