package com.example.crm.vo;

import com.example.crm.entity.Contacts;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * 单元测试：验证 ContactsVo.from 的字段映射与 isPrimaryText 主联系人文案逻辑。
 */
class ContactsVoTest {

    @Test
    void from_mapsBasicFields() {
        Contacts c = new Contacts();
        c.setId(1);
        c.setCustomerId(2);
        c.setName("李明");
        c.setPhone("13800138000");
        c.setEmail("a@b.com");
        c.setPosition("总监");
        c.setIsPrimary(1);

        ContactsVo vo = ContactsVo.from(c);

        assertThat(vo.getId()).isEqualTo(1);
        assertThat(vo.getCustomerId()).isEqualTo(2);
        assertThat(vo.getName()).isEqualTo("李明");
        assertThat(vo.getPhone()).isEqualTo("13800138000");
        assertThat(vo.getPosition()).isEqualTo("总监");
    }

    @Test
    void isPrimaryText_mapsOneToYesZeroToNo() {
        assertThat(ContactsVo.from(primaryContact(1)).getIsPrimaryText()).isEqualTo("是");
        assertThat(ContactsVo.from(primaryContact(0)).getIsPrimaryText()).isEqualTo("否");
    }

    @Test
    void isPrimaryText_nullMapsToNo() {
        assertThat(ContactsVo.from(primaryContact(null)).getIsPrimaryText()).isEqualTo("否");
    }

    private Contacts primaryContact(Integer isPrimary) {
        Contacts c = new Contacts();
        c.setId(1);
        c.setCustomerId(1);
        c.setName("X");
        c.setIsPrimary(isPrimary);
        return c;
    }
}
