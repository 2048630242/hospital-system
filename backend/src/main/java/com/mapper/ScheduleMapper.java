package com.mapper;

import com.pojo.Schedule;
import com.pojo.ScheduleVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ScheduleMapper {
    @Select("select s.id, u.name as doctor_name, s.work_date, s.time_slot, s.total, s.remain " +
            "from schedule s join doctor d on s.doctor_id = d.id join user u on d.user_id = u.id " +
            "order by s.work_date desc, s.time_slot")
    List<ScheduleVO> findAllWithDoctor();

    @Select("select * from schedule where doctor_id = #{doctorId} and remain > 0 order by work_date, time_slot")
    List<Schedule> findByDoctorId(Integer doctorId);

    @Select("select * from schedule where doctor_id = #{doctorId} order by work_date, time_slot")
    List<Schedule> findByDoctorIdAll(Integer doctorId);

    @Select("select * from schedule where id = #{id}")
    Schedule findById(Integer id);

    @Insert("insert into schedule (doctor_id, work_date, time_slot, total, remain) " +
            "values (#{doctorId}, #{workDate}, #{timeSlot}, #{total}, #{total})")
    void insert(Schedule schedule);

    @Delete("delete from schedule where id = #{id}")
    void delete(Integer id);

    @Update("update schedule set total = #{total}, " +
            "remain = #{total} - (select count(*) from appointment a where a.schedule_id = #{id} and a.status <> 2) " +
            "where id = #{id}")
    int updateTotal(@Param("id") Integer id, @Param("total") Integer total);

    @Update("update schedule set remain = remain - 1 where id = #{id} and remain > 0")
    int decrementRemain(Integer id);

    @Update("update schedule set remain = remain + 1 where id = #{id}")
    int incrementRemain(Integer id);
}