package com.guigu.aicompany.pojo.dto;

import lombok.Data;

@Data
public class UserDTO {
    //用户名
    private String userName;
    //头像地址
    private String avatarUrl;
    private String code;
    //身份类型,0是老师，1是家长，2是学生
    private Integer type;
}
