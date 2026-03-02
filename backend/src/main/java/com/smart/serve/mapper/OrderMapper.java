package com.smart.serve.mapper;

import com.smart.serve.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {
    int insert(Order order);
    Order findById(Long id);
    Order findByCreemCheckoutId(String creemCheckoutId);
    List<Order> findByUserId(Long userId);
    List<Order> findByUserIdWithPaging(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    int countByUserId(@Param("userId") Long userId);
    List<Order> findPendingOrdersBefore(@Param("status") String status, @Param("time") LocalDateTime time);
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("creemOrderId") String creemOrderId);
    int updateStatusIfPending(@Param("id") Long id, @Param("status") String status, @Param("creemOrderId") String creemOrderId);
    int updateCreemCheckoutId(@Param("id") Long id, @Param("creemCheckoutId") String creemCheckoutId);
}
