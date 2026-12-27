package com.mapper;

import com.pojo.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    @Select("select * from user where username = #{username}")
    User findByUsername(String username);

    @Select("select count(*) from user where id = #{id}")
    int countById(Integer id);

    @Insert("insert into user (username, password, name, phone, role, create_time) " +
            "values (#{username}, #{password}, #{name}, #{phone}, #{role}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Update("update user set name = #{name} where id = #{id}")
    void updateName(@Param("id") Integer id, @Param("name") String name);

    @Delete("delete from user where id = #{id}")
    void delete(Integer id);
}