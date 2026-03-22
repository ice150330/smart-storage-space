package com.smartstorage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartstorage.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
