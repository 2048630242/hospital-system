package com.mapper;

import com.pojo.Appointment;
import com.pojo.AppointmentVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AppointmentMapper {
    @Insert("insert into appointment (patient_id, doctor_id, schedule_id, appoint_time, status, create_time) " +
            "values (#{patientId}, #{doctorId}, #{scheduleId}, #{appointTime}, #{status}, now())")
    void insert(Appointment appointment);

    @Select("select a.id, u.name as doctor_name, dept.dept_name, a.appoint_time, a.status " +
            "from appointment a " +
            "join doctor d on a.doctor_id = d.id " +
            "join user u on d.user_id = u.id " +
            "join department dept on d.dept_id = dept.id " +
            "where a.patient_id = #{patientId} " +
            "order by a.create_time desc")
    List<AppointmentVO> findByPatientId(Integer patientId);

    @Select("select a.id, u.name as patient_name, u.phone, a.appoint_time, a.status " +
            "from appointment a join user u on a.patient_id = u.id " +
            "where a.doctor_id = #{doctorId} " +
            "order by a.create_time desc")
    List<AppointmentVO> findByDoctorId(Integer doctorId);

    @Select("select * from appointment where id = #{id}")
    Appointment findById(Integer id);

    @Select("select count(*) from appointment where patient_id = #{patientId} and schedule_id = #{scheduleId} and status = 0")
    int countActive(@Param("patientId") Integer patientId, @Param("scheduleId") Integer scheduleId);

    @Select("select count(*) from appointment where schedule_id = #{scheduleId} and status <> 2")
    int countOccupiedBySchedule(Integer scheduleId);

    @Update("update appointment set status = #{status} where id = #{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}