package cn.wisteria.boot.mapperstruct;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class StudentConverterTest {

    @Test
    void testConvert() {
        final StudentConverter converter = StudentConverter.INSTANCE;
        Assertions.assertNotNull(converter);

        List<StudentPO> list = new ArrayList<>();
        StudentPO sp = new StudentPO();
        sp.setId(123);
        sp.setName("test测试");
        sp.setSex("男");
        sp.setAge(20);
        sp.setBirthday(new Date());

        list.add(sp);

        final StudentBO dataProduct = converter.toBo(sp);
        final List<StudentBO> l2 = converter.toDataProductList(list);

        assertNotNull(dataProduct);
        assertNotNull(l2);
        System.out.println(dataProduct);
        System.out.println(l2);
    }

}
