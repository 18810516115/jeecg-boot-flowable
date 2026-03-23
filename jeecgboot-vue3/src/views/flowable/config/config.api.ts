import { defHttp } from '/@/utils/http/axios';

enum Api {
  // 表单绑定管理
  formBindingList = '/flowable/formBinding/list',
  formBindingQueryByProcessKey = '/flowable/formBinding/queryByProcessKey',
  formBindingAdd = '/flowable/formBinding/add',
  formBindingEdit = '/flowable/formBinding/edit',
  formBindingDelete = '/flowable/formBinding/delete',
  // 节点配置管理
  nodeConfigList = '/flowable/nodeConfig/list',
  nodeConfigSave = '/flowable/nodeConfig/save',
  nodeConfigResolveAssignee = '/flowable/nodeConfig/resolveAssignee',
  // 业务审批集成
  businessStart = '/flowable/business/start',
  businessSaveDraft = '/flowable/business/saveDraft',
  businessRevoke = '/flowable/business/revoke',
  businessStatus = '/flowable/business/status',
}

// ==================== 表单绑定管理 ====================

/**
 * 查询表单绑定列表
 */
export const listFormBinding = (params?) => defHttp.get({ url: Api.formBindingList, params });

/**
 * 按流程Key查询表单绑定
 * @param params { processKey }
 */
export const queryFormBindingByProcessKey = (params) =>
  defHttp.get({ url: Api.formBindingQueryByProcessKey, params });

/**
 * 新增表单绑定
 * @param params 绑定数据
 */
export const addFormBinding = (params) => defHttp.post({ url: Api.formBindingAdd, params });

/**
 * 编辑表单绑定
 * @param params 绑定数据
 */
export const editFormBinding = (params) => defHttp.put({ url: Api.formBindingEdit, params });

/**
 * 删除表单绑定
 * @param params { id }
 */
export const deleteFormBinding = (params) =>
  defHttp.delete({ url: Api.formBindingDelete, params }, { joinParamsToUrl: true });


// ==================== 节点配置管理 ====================

/**
 * 查询节点配置列表
 * @param params { processKey }
 */
export const listNodeConfig = (params) => defHttp.get({ url: Api.nodeConfigList, params });

/**
 * 批量保存节点配置
 * @param params 节点配置数组
 */
export const saveNodeConfig = (params) => defHttp.post({ url: Api.nodeConfigSave, params });

/**
 * 解析节点审批人
 * @param params { processKey, nodeId }
 */
export const resolveAssignee = (params) => defHttp.get({ url: Api.nodeConfigResolveAssignee, params });

// ==================== 业务审批集成 ====================

/**
 * 发起审批流程
 * @param params { tableName, businessKey, variables? }
 */
export const startProcess = (params) => defHttp.post({ url: Api.businessStart, params });

/**
 * 保存草稿
 * @param params { tableName, businessKey }
 */
export const saveDraft = (params) => defHttp.post({ url: Api.businessSaveDraft, params });

/**
 * 撤回审批流程
 * @param params { processInstanceId }
 */
export const revokeProcess = (params) => defHttp.post({ url: Api.businessRevoke, params });

/**
 * 查询业务审批状态
 * @param params { tableName, businessKey }
 */
export const getBusinessStatus = (params) => defHttp.get({ url: Api.businessStatus, params });
