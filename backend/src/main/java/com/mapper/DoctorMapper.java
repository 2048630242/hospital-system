package com.mapper;

import com.pojo.Doctor;
import com.pojo.DoctorVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DoctorMapper {
    String SELECT_VO = "select d.id, u.name, d.title, d.dept_id, dept.dept_name, d.introduction " +
            "from doctor d join user u on d.user_id = u.id " +
            "left join department dept on d.dept_id = dept.id ";

    @Select(SELECT_VO + "order by d.id")
    List<DoctorVO> findAll();

    @Select(SELECT_VO + "where d.dept_id = #{deptId} order by d.id")
    List<DoctorVO> findByDeptId(Integer deptId);

    @Select(SELECT_VO + "where d.id = #{id}")
    DoctorVO getDetail(Integer id);

    @Select("select * from doctor where id = #{id}")
    Doctor findById(Integer id);

    @Select("select * from doctor where user_id = #{userId}")
    Doctor findByUserId(Integer userId);

    @Insert("insert into doctor (user_id, dept_id, title, introduction) values (#{userId}, #{deptId}, #{title}, #{introduction})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Doctor doctor);

    @Update("update doctor set dept_id = #{deptId}, title = #{title}, introduction = #{introduction} where id = #{id}")
    void update(Doctor doctor);

    @Delete("delete from doctor where id = #{id}")
    void delete(Integer id);
}
