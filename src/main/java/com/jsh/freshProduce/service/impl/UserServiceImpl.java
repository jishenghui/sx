package com.jsh.freshProduce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jsh.freshProduce.entity.User;
import com.jsh.freshProduce.mapper.UserMapper;
import com.jsh.freshProduce.service.IUserService;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.utils.BCryptUtil;
import com.jsh.freshProduce.utils.UserContext;
import com.jsh.freshProduce.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public AjaxJson login(User user, HttpServletRequest request) {
        if (user == null || user.getUsername() == null || user.getUsername().isEmpty() || user.getPassword() == null || user.getPassword().isEmpty()) {
            return AjaxJson.getError("用户名或密码为空");
        }
        User u = this.getOne(new QueryWrapper<User>().eq("username", user.getUsername()).eq("role",user.getRole()));
        if (u == null) return AjaxJson.getError("用户不存在");
        if (!BCryptUtil.matches(user.getPassword(), u.getPassword())) return AjaxJson.getError("密码错误");
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(u, vo);
        request.getSession().setAttribute("fresh_user", vo);
        return AjaxJson.getSuccessData(vo);
    }

    @Override
    public AjaxJson register(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isEmpty() || user.getPassword() == null || user.getPassword().isEmpty()) {
            return AjaxJson.getError("用户名或密码为空");
        }
        User u = this.getOne(new QueryWrapper<User>().eq("username", user.getUsername()));
        if(u!=null)return AjaxJson.getError("用户已存在");
        user.setPassword(BCryptUtil.encode(user.getPassword()));
        return this.save(user) ? AjaxJson.getSuccess("注册成功") : AjaxJson.getError("注册失败");
    }

    @Override
    public AjaxJson updatePassword(String oldPassword, String newPassword,HttpServletRequest request) {
        UserVO currentUser = UserContext.getCurrentUser();
        if(currentUser==null)return AjaxJson.getNotLogin();
        User u = this.getOne(new QueryWrapper<User>().eq("username", currentUser.getUsername()));
        if(u==null)return AjaxJson.getError("用户不存在");
        if(!BCryptUtil.matches(oldPassword, u.getPassword()))return AjaxJson.getError("旧密码错误");
        u.setPassword(BCryptUtil.encode(newPassword));
        boolean b = this.updateById(u);
        if( b){
            request.getSession().removeAttribute("fresh_user");
            return AjaxJson.getSuccess("修改成功");
        }else {
            return AjaxJson.getError("修改失败");
        }
    }

    @Override
    public AjaxJson getInfo() {
        UserVO currentUser = UserContext.getCurrentUser();
        return currentUser == null ? AjaxJson.getNotLogin() : AjaxJson.getSuccessData(currentUser);
    }

    @Override
    public AjaxJson myUpdate(User user) {
        UserVO currentUser = UserContext.getCurrentUser();
        if(currentUser==null)return AjaxJson.getNotLogin();
        user.setUserId(currentUser.getUserId());
        return this.updateById(user) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }

}
