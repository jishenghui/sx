package com.jsh.freshProduce.controller;


import com.jsh.freshProduce.entity.User;
import com.jsh.freshProduce.service.IUserService;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.utils.BCryptUtil;
import com.jsh.freshProduce.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    IUserService userService;

    /**
     * 登陆接口
     */
    @PostMapping("/login")
    public AjaxJson login(@RequestBody User user, HttpServletRequest request) {
        System.out.println("用户抵达");
        return userService.login(user, request);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public AjaxJson register(@RequestBody User user) {
        return userService.register(user);
    }

    /**
     * 修改密码
     */
    @PostMapping("/updatePassword")
    public AjaxJson updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword, HttpServletRequest request) {
        return userService.updatePassword(oldPassword, newPassword, request);
    }

    /**
     * 登出
     */
    @PostMapping("/logout")
    public AjaxJson logout(HttpServletRequest request) {
        System.out.println("用户登出"+ UserContext.getCurrentUser());
        request.getSession().removeAttribute("fresh_user");
        return AjaxJson.getSuccess("登出成功");
    }

    /**
     * 本人详情
     */
    @GetMapping("/info")
    public AjaxJson info() {
        return userService.getInfo();
    }

    /**
     * 本人修改
     */
    @PostMapping("/myUpdate")
    public AjaxJson myUpdate(@RequestBody User user) {
        return userService.myUpdate(user);
    }

    /**
     * 增删改查
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(userService.list());
    }

    @PostMapping("/add")
    public AjaxJson add(@RequestBody User user) {
        user.setPassword(BCryptUtil.encode(user.getPassword()));
        return userService.save(user) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    @PostMapping("/update")
    public AjaxJson update(@RequestBody User user) {
        return userService.updateById(user) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }

    @PostMapping("/delete")
    public AjaxJson delete(@RequestParam String id) {
        return userService.removeById(id) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }


}
