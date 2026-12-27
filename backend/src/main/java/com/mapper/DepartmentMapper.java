package com.mapper;

import com.pojo.Department;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DepartmentMapper {
    @Select("select * from department order by id")
    List<Department> findAll();

    @Insert("insert into department (dept_name, description, create_time) values (#{deptName}, #{description}, now())")
    void insert(Department department);

    @Update("update department set dept_name = #{deptName}, description = #{description} where id = #{id}")
    void update(Department department);

    @Delete("delete from department where id = #{id}")
    void delete(Integer id);
}
