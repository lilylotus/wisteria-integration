package cn.wisteria.boot.labs.loader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.type.MethodMetadata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoaderBeanDefinitionRegistryPostProcessor implements BeanDefinitionRegistryPostProcessor, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoaderBeanDefinitionRegistryPostProcessor.class);

    private BeanDefinitionRegistry registry;

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        log.info("LoaderBeanDefinitionRegistryPostProcessor");
        // 这个先执行，在执行 postProcessBeanFactory
        this.registry = registry;
        // TODO: 添加新的 bean 定义
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        String[] beanDefinitionNames = beanFactory.getBeanDefinitionNames();
        log.info("postProcessBeanFactory bean definition count [{}]", beanDefinitionNames.length);

        Map<String, String> beanNameMapClass = new HashMap<>(64);
        Map<String, BeanDefinition> beanNameMapdef = new HashMap<>(64);
        Map<String, List<BeanDefinition>> beanClassMapDef = new HashMap<>(64);
        // 修改现有 bean 定义元数据
        for (String beanName : beanDefinitionNames) {
            BeanDefinition def = beanFactory.getBeanDefinition(beanName);
            beanNameMapdef.put(beanName, def);

            String beanClassName = def.getBeanClassName();
            if (null == beanClassName && def instanceof AnnotatedBeanDefinition) {
                AnnotatedBeanDefinition annotatedBeanDefinition = (AnnotatedBeanDefinition) def;
                MethodMetadata factoryMethodMetadata = annotatedBeanDefinition.getFactoryMethodMetadata();
                if (null != factoryMethodMetadata) {
                    beanClassName = factoryMethodMetadata.getReturnTypeName();
                }
            }

            if (null != beanClassName) {
                beanNameMapClass.put(beanName, beanClassName);
                beanClassMapDef.computeIfAbsent(beanClassName, k -> new ArrayList<>(4)).add(def);
            }
        }
        // 修改 Bean 的定义
        Class<Object> replaceClass = Object.class;
        ReplaceBean replaceBean = replaceClass.getAnnotation(ReplaceBean.class);
        if (null != replaceBean) {
            String fromBeanName = replaceBean.beanName();
            try {
                beanFactory.getBeanDefinition(fromBeanName);
                BeanDefinitionBuilder builder = BeanDefinitionBuilder.genericBeanDefinition(replaceClass);
                AbstractBeanDefinition def = builder.getBeanDefinition();
                if (null != registry) {
                    log.info("replace bean [{}] definition to [{}}", fromBeanName, replaceClass.getName());
                    // TODO: 需要校验替换的 Bean 和现有的这个 Bean 定义是否兼容，都实现了相同了接口或继承自此类
                    registry.removeBeanDefinition(fromBeanName);
                    registry.registerBeanDefinition(fromBeanName, def);
                }
            } catch (NoSuchBeanDefinitionException e) {
                log.error("No such bean [{}] definition", fromBeanName);
            }
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

}
