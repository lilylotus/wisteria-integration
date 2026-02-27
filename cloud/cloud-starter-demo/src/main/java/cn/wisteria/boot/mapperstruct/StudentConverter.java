package cn.wisteria.boot.mapperstruct;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * MapStruct 是一个 Java 注解处理器，用于在编译时自动生成类型安全、高性能的对象映射代码
 * 只需要创建一个接口，剩下的交给 MapStruct
 * 通过设置 componentModel = “spring”，mapstruct 会在生成的实现类上添加 @Component注解，使其成为 Spring 管理的 Bean，从而可以在其他组件中通过依赖注入方式使用
 */
@Mapper
public interface StudentConverter {

    // 获取映射器实例
    StudentConverter INSTANCE = Mappers.getMapper(StudentConverter.class);

    /**
     * 将单个 DTO 转换为实体。
     * MapStruct 会自动映射所有同名、同类型的字段。
     * 我们只需为有特殊转换需求的字段（如日期格式）添加规则。
     *
     * @param dto 源 DTO 对象
     * @return 转换后的实体对象
     */
    //@Mapping(source = "birthday", target = "birthday", dateFormat = "yyyy-MM-dd HH:mm:ss")
//    @Mapping(source = "birthday", target = "birthday")
    StudentBO toBo(StudentPO dto);

    /**
     * 将 DTO 列表转换为实体列表。
     * MapStruct 会自动复用上面的 toEntity 方法来处理列表中的每一个元素。
     *
     * @param dtoList 源 DTO 列表
     * @return 转换后的实体列表
     */
    List<StudentBO> toDataProductList(List<StudentPO> dtoList);

}
