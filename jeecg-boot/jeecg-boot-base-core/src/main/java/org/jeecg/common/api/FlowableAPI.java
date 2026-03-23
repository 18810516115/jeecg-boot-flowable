package org.jeecg.common.api;

import org.jeecg.common.api.vo.flowable.SysCategoryVo;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.api.vo.flowable.SysUserVo;

import java.util.List;

public interface FlowableAPI {
    /**
     * 获取当前登录用户
     *
     * @return 当前登录用户信息
     */
    public SysUserVo getLoginUser();
    /**
     * 所有用户
     * @return
     */
    List<SysUserVo> getAllUser();
    /**
     * 通过角色id获取用户
     * @return
     */
    List<SysUserVo> getUsersByRoleId(String roleId);
    /**
     * 根据用户username查询用户信息
     * @param username
     * @return
     */
    SysUserVo getUserByUsername(String username);

    /**
     * 获取所有角色
     * @return
     */
    public List<SysRoleVo> getAllRole();

    /**
     * 根据id获取角色
     * @return
     */
    public SysRoleVo getRoleById(String id);

    /**
     * 获取用户角色
     * @return
     */
    public List<String> getUserRole(String userid);

    /**
     * 获取所有流程分类
     * @return
     */
    List<SysCategoryVo> getAllCategory();

    /**
     * 通过用户账号查询部门 name
     * @param username
     * @return 部门 name
     */
    List<String> getDepartNamesByUsername(String username);

    /**
     * 发消息
     * @param fromUser
     * @param toUser
     * @param title
     * @param msgContent
     * @param setMsgCategory
     */
    void sendSysAnnouncement(String fromUser, String toUser, String title, String msgContent, String setMsgCategory);

    /**
     * 获取流程发送消息基地址
     * @return
     */
    String getBaseUrl();

    /**
     * 8通过用户账号查询部门集合
     * @param username
     * @return 部门 id
     */
    List<String> getDepartIdsByUsername(String username);

    /**
     * 获取部门负责人List<String>
     * @return
     */
    List<String> getDeptHeadByDepId(String deptId);
}
