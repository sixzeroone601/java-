package com.example.crm.vo;

import com.example.crm.entity.Customers;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * 单元测试：验证 CustomersVo.from 的字段映射与 statusText 状态文案逻辑。
 */
class CustomersVoTest {

    @Test
    void from_mapsBasicFields() {
        Customers c = new Customers();
        c.setId(1);
        c.setName("华为");
        c.setIndustry("科技");
        c.setSource("官网");
        c.setOwnerId(2);
        c.setAddress("深圳");
        c.setStatus(1);

        CustomersVo vo = CustomersVo.from(c);

        assertThat(vo.getId()).isEqualTo(1);
        assertThat(vo.getName()).isEqualTo("华为");
        assertThat(vo.getIndustry()).isEqualTo("科技");
        assertThat(vo.getOwnerId()).isEqualTo(2);
        assertThat(vo.getAddress()).isEqualTo("深圳");
    }

    @Test
    void statusText_mapsKnownStatuses() {
        assertThat(CustomersVo.from(statusCustomer(1)).getStatusText()).isEqualTo("潜在");
        assertThat(CustomersVo.from(statusCustomer(2)).getStatusText()).isEqualTo("跟进中");
        assertThat(CustomersVo.from(statusCustomer(3)).getStatusText()).isEqualTo("已成交");
        assertThat(CustomersVo.from(statusCustomer(4)).getStatusText()).isEqualTo("流失");
    }

    @Test
    void statusText_mapsUnknownStatusToUnknown() {
        assertThat(CustomersVo.from(statusCustomer(99)).getStatusText()).isEqualTo("未知");
    }

    private Customers statusCustomer(Integer status) {
        Customers c = new Customers();
        c.setId(1);
        c.setName("X");
        c.setStatus(status);
        return c;
    }
}
