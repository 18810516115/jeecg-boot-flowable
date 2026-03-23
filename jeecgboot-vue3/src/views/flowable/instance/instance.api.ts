import { defHttp } from '/@/utils/http/axios';

enum Api {
  list = '/flowable/instance/list',
  history = '/flowable/instance/history',
  detail = '/flowable/instance/detail',
  suspend = '/flowable/instance/suspend',
  activate = '/flowable/instance/activate',
  terminate = '/flowable/instance/terminate',
}

/**
 * 分页查询运行中流程实例列表
 * @param params { pageNo, pageSize, processName? }
 */
export const listInstance = (params) => defHttp.get({ url: Api.list, params });

/**
 * 分页查询已完成流程实例列表
 * @param params { pageNo, pageSize, processName? }
 */
export const listHistory = (params) => defHttp.get({ url: Api.history, params });

/**
 * 获取流程实例详情（含高亮节点和审批历史）
 * @param instanceId 流程实例ID
 */
export const getInstanceDetail = (instanceId: string) => defHttp.get({ url: `${Api.detail}/${instanceId}` });

/**
 * 挂起流程实例
 * @param instanceId 流程实例ID
 */
export const suspendInstance = (instanceId: string) => defHttp.put({ url: `${Api.suspend}/${instanceId}` });

/**
 * 激活流程实例
 * @param instanceId 流程实例ID
 */
export const activateInstance = (instanceId: string) => defHttp.put({ url: `${Api.activate}/${instanceId}` });

/**
 * 终止流程实例
 * @param instanceId 流程实例ID
 * @param params { reason }
 */
export const terminateInstance = (instanceId: string, params) =>
  defHttp.delete({ url: `${Api.terminate}/${instanceId}`, params });
