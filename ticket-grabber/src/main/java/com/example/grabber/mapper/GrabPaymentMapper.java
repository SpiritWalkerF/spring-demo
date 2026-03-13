package com.example.grabber.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.grabber.entity.GrabPayment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付账户 Mapper 接口
 *
 * @author Developer
 * @date 2024-01-01
 */
@Mapper
public interface GrabPaymentMapper extends BaseMapper<GrabPayment> {
}
