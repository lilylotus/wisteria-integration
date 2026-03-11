package cn.wisteria.boot.labs.refresh;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.servlet.handler.BeanNameUrlHandlerMapping;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CloudRefreshService implements ApplicationContextAware, BeanFactoryAware {

    private static final Logger log = LoggerFactory.getLogger(CloudRefreshService.class);

    private final BeanNameUrlHandlerMapping beanNameHandlerMapping;
    private ConfigurableApplicationContext ctx = null;

    private DefaultListableBeanFactory defaultBeanFactory = null;

    public CloudRefreshService(BeanNameUrlHandlerMapping beanNameHandlerMapping) {
        this.beanNameHandlerMapping = beanNameHandlerMapping;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.ctx = (ConfigurableApplicationContext) applicationContext;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        defaultBeanFactory = (DefaultListableBeanFactory) beanFactory;
    }

    public void refresh2(String name, Class<?> clazz) {
        String[] beanNamesForType = ctx.getBeanNamesForType(clazz);
        if (null == beanNamesForType) {
            return;
        }

        for (String beanName : beanNamesForType) {
            // 0. 保存 bean 关联依赖
            Map<String, Set<String>> dependentBeanMap = new HashMap<>(8);
            recursiveBeanDependencies(dependentBeanMap, beanName);
            // 1. 移除旧单例实例
            defaultBeanFactory.destroySingleton(beanName);
            for (Map.Entry<String, Set<String>> et : dependentBeanMap.entrySet()) {
                String bean = et.getKey();
                Set<String> dpSet = et.getValue();
                for (String dpBean : dpSet) {
                    defaultBeanFactory.registerDependentBean(bean, dpBean);
                }
            }
        }

        // 2. 注册新实例
        // ctx.getBeanFactory().registerSingleton(beanName, new RefreshService());
    }

    public void recursiveBeanDependencies(Map<String, Set<String>> dp, String beanName) {
        String[] dependentBeans = defaultBeanFactory.getDependentBeans(beanName);
        Set<String> st = dp.computeIfAbsent(beanName, k -> new HashSet<>());
        for (String dependentBean : dependentBeans) {
            st.add(dependentBean);
            recursiveBeanDependencies(dp, dependentBean);
        }
    }

    public void refresh(String name, Class<?> clazz) {
        Object bean = ctx.getBean(clazz);
        if (null == bean) {
            bean = ctx.getBean(name, clazz);
        }

        String[] beanNamesForType = ctx.getBeanNamesForType(clazz);
        String beanName = null;
        if (null != beanNamesForType && beanNamesForType.length > 0) {
            beanName = beanNamesForType[0];
        }

        log.info("bean name [{}] bean [{}]", beanName, bean);
        if (null != bean) {
            ctx.getBeanFactory().destroyBean(beanName, bean);
            Object newInstance = ctx.getBean(beanName, clazz);
            log.info("old [{}] new [{}]", bean.hashCode(), newInstance.hashCode());
        }
    }

}
