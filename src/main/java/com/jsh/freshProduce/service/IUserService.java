package com.jsh.freshProduce.service;

import com.jsh.freshProduce.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jsh.freshProduce.utils.AjaxJson;
import jakarta.servlet.http.HttpServletRequest;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
public interface IUserService extends IService<User> {

    AjaxJson login(User user, HttpServletRequest request);

    AjaxJson register(User user);

    AjaxJson updatePassword(String oldPassword, String newPassword,HttpServletRequest request);

    AjaxJson getInfo();

    AjaxJson myUpdate(User user);
}
