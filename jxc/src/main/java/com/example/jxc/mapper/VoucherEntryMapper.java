package com.example.jxc.mapper;

import com.example.jxc.entity.VoucherEntry;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会计凭证分录Mapper
 */
public interface VoucherEntryMapper extends BaseMapper<VoucherEntry> {

    /**
     * 根据凭证ID查询分录
     */
    @Select("SELECT * FROM voucher_entry WHERE voucher_id = #{voucherId} AND deleted = 0 ORDER BY sort_order")
    List<VoucherEntry> selectByVoucherId(@Param("voucherId") Long voucherId);
}