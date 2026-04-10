package com.yejian.domain.finance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yejian.domain.finance.domain.entity.FinanceRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FinanceRecordMapper extends BaseMapper<FinanceRecord> {
}
