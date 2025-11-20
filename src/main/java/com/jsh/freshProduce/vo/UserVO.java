package com.jsh.freshProduce.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @Title: UserVO
 * @Author 纪圣辉
 * @Package com.jsh.freshProduce.vo
 * @Date 2025/11/18 13:05
 * @description:
 */
@Data
public class UserVO {
    /**
     * 用户唯一标识
     */
    @TableId(value = "user_id", type = IdType.AUTO)
    private Integer userId;

    /**
     * 登录用户名
     */
    private String username;

    /**
     * 权限（user=普通用户，admin=管理员）
     */
    private String role;

}
