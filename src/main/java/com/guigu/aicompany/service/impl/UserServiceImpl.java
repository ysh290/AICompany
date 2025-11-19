package com.guigu.aicompany.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guigu.aicompany.common.BaseResult;
import com.guigu.aicompany.constants.UserConstants;
import com.guigu.aicompany.mapper.UserMapper;
import com.guigu.aicompany.pojo.dto.UserDTO;
import com.guigu.aicompany.pojo.enity.User;
import com.guigu.aicompany.properties.WxLoginProperties;
import com.guigu.aicompany.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.guigu.aicompany.utils.HttpUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    WxLoginProperties wxLoginProperties;

    @Resource
    private UserMapper userMapper;

    @Override
    public BaseResult<?> login(UserDTO userDTO) throws IOException{
        String openId = getOpenId(userDTO.getCode());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenId, openId));
        if(user == null){
//            User newUser = new User(user.getUserName(),null,null,user.getAvatarUrl(),null,user.getType(),null,openId);
            User newUser =new User();
            BeanUtils.copyProperties(userDTO,newUser);
            newUser.setOpenId(openId);
            userMapper.insert(newUser);
            user = newUser;
        }
        if(!Objects.equals(userDTO.getUserName(), user.getUserName())){//更新用户名
            user.setUserName(user.getUserName());
            userMapper.update(user, new LambdaQueryWrapper<User>().eq(User::getOpenId,openId));
        }
        if(!Objects.equals(userDTO.getAvatarUrl(), user.getAvatarUrl())){
            user.setAvatarUrl(userDTO.getAvatarUrl());
            userMapper.update(user, new LambdaQueryWrapper<User>().eq(User::getOpenId,openId));
        }
        return BaseResult.success("登录成功");
    }
    public String getOpenId(String code) throws IOException {
        //构建请求参数
        Map<String, Object> map = new HashMap<>();
        map.put(UserConstants.WX_LOGIN.APP_ID, wxLoginProperties.getAppId());
        map.put(UserConstants.WX_LOGIN.APP_SECRET,wxLoginProperties.getAppSecret());
        map.put(UserConstants.WX_LOGIN.JS_CODE,code);
        map.put(UserConstants.WX_LOGIN.GRANT_TYPE, UserConstants.WX_LOGIN.GRANT_TYPE_VALUE);
        String jsonString = HttpUtil.doGet(wxLoginProperties.getServerAddress(),map);
        ObjectMapper mapper = new ObjectMapper();
        String openId = null;

        JsonNode jsonNode = mapper.readTree(jsonString);
        openId = jsonNode.get(UserConstants.WX_LOGIN.OPEN_ID).asText();

        return openId;
    }
}
