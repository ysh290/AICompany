package com.guigu.aicompany.service;

import com.guigu.aicompany.common.BaseResult;
import com.guigu.aicompany.pojo.dto.UserDTO;

import java.io.IOException;

public interface UserService {
    BaseResult<?> login(UserDTO userDTO) throws IOException;
}
