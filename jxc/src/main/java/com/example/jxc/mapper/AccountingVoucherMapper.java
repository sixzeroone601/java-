package com.example.jxc.mapper;

import com.example.jxc.entity.AccountingVoucher;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会计凭证Mapper
 */
public interface AccountingVoucherMapper extends BaseMapper<AccountingVoucher> {

    /**
     * 根据凭证号查询
     */
    @Select("SELECT * FROM accounting_voucher WHERE voucher_no = #{voucherNo} AND deleted = 0")
    AccountingVoucher selectByVoucherNo(@Param("voucherNo") String voucherNo);

    /**
     * 根据业务单据ID查询凭证
     */
    @Select("SELECT * FROM accounting_voucher WHERE business_id = #{businessId} AND deleted = 0")
    List<AccountingVoucher> selectByBusinessId(@Param("businessId") Long businessId);
}