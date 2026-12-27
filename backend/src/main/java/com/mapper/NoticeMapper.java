package com.mapper;

import com.pojo.Notice;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NoticeMapper {
    @Select("select * from notice order by create_time desc")
    List<Notice> findAll();

    @Insert("insert into notice (title, content, create_time) values (#{title}, #{content}, now())")
    void insert(Notice notice);

    @Delete("delete from notice where id = #{id}")
    void delete(Integer id);
}
