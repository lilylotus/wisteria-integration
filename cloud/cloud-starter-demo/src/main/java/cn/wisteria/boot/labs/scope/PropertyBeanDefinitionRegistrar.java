package cn.wisteria.boot.labs.scope;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.beans.factory.config.BeanDefinitionHolder;
import org.springframework.beans.factory.support.*;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PropertyBeanDefinitionRegistrar implements ImportBeanDefinitionRegistrar {

    private final BeanNameGenerator beanNameGenerator = AnnotationBeanNameGenerator.INSTANCE;

    private final Class<PropertyScopeFactoryBean> factoryBeanClass = PropertyScopeFactoryBean.class;

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        List<GenericBeanDefinition> beanDefinitions = buildScopeBeanDefinitions();
        for (GenericBeanDefinition candidate : beanDefinitions) {
            String beanName = beanNameGenerator.generateBeanName(candidate, registry);
            candidate.setBeanClass(factoryBeanClass);
            log.info("registry bean [{}]", beanName);
            BeanDefinitionHolder definitionHolder = new BeanDefinitionHolder(candidate, beanName);
            definitionHolder = ScopedProxyUtils.createScopedProxy(definitionHolder, registry, true);
            BeanDefinitionReaderUtils.registerBeanDefinition(definitionHolder, registry);
        }
    }

    private List<GenericBeanDefinition> buildScopeBeanDefinitions() {
        List<GenericBeanDefinition> beanDefinitions = new ArrayList<>();

        String[] scanClass = new String[]{PropertyScopeHolder.PropertyBean.class.getName(), PropertyScopeHolder.PropertyBean2.class.getName()};

        for (String beanClassName : scanClass) {
            GenericBeanDefinition definition = new GenericBeanDefinition();

            definition.getConstructorArgumentValues().addGenericArgumentValue(beanClassName);
            definition.setBeanClassName(beanClassName);
            definition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
            definition.setScope(PropertyScope.PROPERTY_SCOPE);

            beanDefinitions.add(definition);
        }

        return beanDefinitions;
    }


}
