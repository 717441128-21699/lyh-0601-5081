package com.smartfire.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartfire.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {
}
