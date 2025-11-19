package com.guigu.aicompany.controller;

import com.guigu.aicompany.common.BaseResult;
import com.guigu.aicompany.pojo.dto.UserDTO;
import com.guigu.aicompany.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * 用户相关接口
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;


    @PostMapping("/login")
    public BaseResult<?> login(@RequestBody UserDTO userDTO) throws IOException {
        return userService.login(userDTO);
    }


}
