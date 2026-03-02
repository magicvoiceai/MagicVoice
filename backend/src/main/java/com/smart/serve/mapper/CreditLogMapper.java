package com.smart.serve.mapper;

import com.smart.serve.entity.CreditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CreditLogMapper {
    int insert(CreditLog creditLog);
    
    List<CreditLog> findByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    
    int countByUserId(@Param("userId") Long userId);
}
