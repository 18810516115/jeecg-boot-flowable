import { defHttp } from '/@/utils/http/axios';

enum Api {
  todo = '/flowable/task/todo',
  done = '/flowable/task/done',
  detail = '/flowable/task/detail',
  approve = '/flowable/task/approve',
  reject = '/flowable/task/reject',
  transfer = '/flowable/task/transfer',
  delegate = '/flowable/task/delegate',
}

/**
 * 分页查询待办任务列表
 * @param params { pageNo, pageSize }
 */
export const listTodo = (params) => defHttp.get({ url: Api.todo, params });

/**
 * 分页查询已办任务列表
 * @param params { pageNo, pageSize }
 */
export const listDone = (params) => defHttp.get({ url: Api.done, params });

/**
 * 获取任务详情
 * @param taskId 任务ID
 */
export const getTaskDetail = (taskId: string) => defHttp.get({ url: `${Api.detail}/${taskId}` });

/**
 * 审批通过
 * @param params { taskId, comment }
 */
export const approveTask = (params) => defHttp.post({ url: Api.approve, params });

/**
 * 审批驳回
 * @param params { taskId, comment, targetNodeId }
 */
export const rejectTask = (params) => defHttp.post({ url: Api.reject, params });

/**
 * 转办任务
 * @param params { taskId, targetUserId, comment }
 */
export const transferTask = (params) => defHttp.post({ url: Api.transfer, params });

/**
 * 委派任务
 * @param params { taskId, targetUserId, comment }
 */
export const delegateTask = (params) => defHttp.post({ url: Api.delegate, params });
