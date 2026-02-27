package cn.wisteria.boot.mapperstruct;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-02-26T16:46:19+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 11.0.24 (Oracle Corporation)"
)
public class StudentConverterImpl implements StudentConverter {

    @Override
    public StudentBO toBo(StudentPO dto) {
        if ( dto == null ) {
            return null;
        }

        StudentBO studentBO = new StudentBO();

        studentBO.setId( dto.getId() );
        studentBO.setName( dto.getName() );
        studentBO.setAge( dto.getAge() );
        studentBO.setSex( dto.getSex() );
        studentBO.setBirthday( dto.getBirthday() );

        return studentBO;
    }

    @Override
    public List<StudentBO> toDataProductList(List<StudentPO> dtoList) {
        if ( dtoList == null ) {
            return null;
        }

        List<StudentBO> list = new ArrayList<StudentBO>( dtoList.size() );
        for ( StudentPO studentPO : dtoList ) {
            list.add( toBo( studentPO ) );
        }

        return list;
    }
}
