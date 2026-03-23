package org.jeecg.modules.flowable.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.api.vo.flowable.SysCategoryVo;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.api.vo.flowable.SysUserVo;
import org.jeecg.common.api.vo.flowable.SysUserRoleVo;
import org.jeecg.common.api.FlowableAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FlowSystemServiceImpl implements FlowableAPI {

    @Autowired
    ISysBaseAPI sysBaseAPI;

    @Override
    public SysUserVo getLoginUser() {
        LoginUser sysUser = null;
        SysUserVo copyProperties = null;
        try {
            sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            copyProperties = BeanUtil.copyProperties(sysUser, SysUserVo.class);
        } catch (Exception e) {
            //e.printStackTrace();
        }
        return copyProperties;
    }

    @Override
    public List<SysUserVo> getAllUser() {
        return sysBaseAPI.getAllUser();
    }

    @Override
    public List<SysUserVo> getUsersByRoleId(String roleId) {
        return sysBaseAPI.getUsersByRoleId(roleId);
    }


    @Override
    public SysUserVo getUserByUsername(String username) {
        LoginUser userByName = sysBaseAPI.getUserByName(username);
        return userByName == null ? null : BeanUtil.copyProperties(userByName, SysUserVo.class);
    }

    @Override
    public List<SysRoleVo> getAllRole() {
        return sysBaseAPI.getAllRole();
    }

    @Override
    public SysRoleVo getRoleById(String id) {
        return sysBaseAPI.getRoleById(id);
    }

    @Override
    public List<String> getUserRole(String userId) {
        return sysBaseAPI.getUserRole(userId);
    }
    @Override
    public List<SysCategoryVo> getAllCategory() {
        return sysBaseAPI.getAllCategory();
    }

    @Override
    public List<String> getDepartNamesByUsername(String username) {
        List<String> departNamesByUsername = sysBaseAPI.getDepartNamesByUsername(username);
        return departNamesByUsername;
    }

    @Override
    public void sendSysAnnouncement(String fromUser, String toUser, String title, String msgContent,
                                    String setMsgCategory) {
        // TODO Auto-generated method stub
        MessageDTO messagedto = new MessageDTO();
        messagedto.setContent(msgContent);
        messagedto.setCategory(setMsgCategory);
        messagedto.setFromUser(fromUser);
        messagedto.setTitle(title);
        messagedto.setToUser(toUser);
        sysBaseAPI.sendSysAnnouncement(messagedto);
    }

    @Override
    public String getBaseUrl() {
        return sysBaseAPI.getBaseUrl();
    }

    @Override
    public List<String> getDeptHeadByDepId(String deptId) {
        return sysBaseAPI.getDeptHeadByDepId(deptId);
    }

    @Override
    public List<String> getDepartIdsByUsername(String username) {
        return sysBaseAPI.getDepartIdsByUsername(username);
    }


}
