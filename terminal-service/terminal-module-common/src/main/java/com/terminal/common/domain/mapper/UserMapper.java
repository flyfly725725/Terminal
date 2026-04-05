package com.terminal.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.terminal.common.domain.entity.UserDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * ClassName: UserMapper
 * Package: com.terminal.common.domain.mapper
 * Description:
 *
 * @Author: Smile
 * @Create: 25-4-20 8:28
 * @Version 1.0
 */
public interface  UserMapper extends BaseMapper<UserDO> {

    default UserDO findByUsername(String username) {
        LambdaQueryWrapper<UserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserDO::getUsername, username);
        return selectOne(wrapper);
    }

    default int UpdateAdminUserPasswordReqVO(String username, String password){
        LambdaUpdateWrapper<UserDO> wrapper = new LambdaUpdateWrapper<>();

        //设置需要更新的字段
        wrapper.set(UserDO::getPassword, password);
        wrapper.set(UserDO::getUpdateTime, LocalDateTime.now());

        //更新的条件设�?
        wrapper.eq(UserDO::getUsername, username);

        return update(null, wrapper);
    }
}
