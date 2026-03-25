import { defHttp } from '/@/utils/http/axios';

enum Api {
  //deploy = '/flowable/definition/save',
  deploy = '/flowable/model/create',
  list = '/flowable/definition/list',
  bpmnXml = '/flowable/definition/bpmnXml',
  suspend = '/flowable/definition/suspend',
  activate = '/flowable/definition/activate',
  delete = '/flowable/definition/delete',
}

/**
 * 部署流程定义
 * @param params { name, category, bpmnXml }
 */
export const deployProcess = (params) => defHttp.post({ url: Api.deploy, params });

/**
 * 分页查询流程定义列表
 * @param params { pageNo, pageSize, name?, category? }
 */
export const listDefinition = (params) => defHttp.get({ url: Api.list, params });

/**
 * 获取流程定义 BPMN XML
 * @param definitionId 流程定义ID
 */
export const getBpmnXml = (definitionId: string) => defHttp.get({ url: `${Api.bpmnXml}/${definitionId}` });

/**
 * 挂起流程定义
 * @param definitionId 流程定义ID
 */
export const suspendDefinition = (definitionId: string) => defHttp.put({ url: `${Api.suspend}/${definitionId}` });

/**
 * 激活流程定义
 * @param definitionId 流程定义ID
 */
export const activateDefinition = (definitionId: string) => defHttp.put({ url: `${Api.activate}/${definitionId}` });

/**
 * 删除流程定义
 * @param deploymentId 部署ID
 */
export const deleteDefinition = (deploymentId: string) => defHttp.delete({ url: `${Api.delete}/${deploymentId}` });

