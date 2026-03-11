package cn.wisteria.boot.labs.scope;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.cloud.context.scope.GenericScope;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.Ordered;

public class PropertyScope extends GenericScope implements ApplicationContextAware, Ordered {

    public static final String PROPERTY_SCOPE = "property";
    private int order = Ordered.LOWEST_PRECEDENCE - 200;

    private ApplicationContext context;
    private BeanDefinitionRegistry registry;

    public PropertyScope() {
        super.setName(PROPERTY_SCOPE);
    }

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        this.registry = registry;
        super.postProcessBeanDefinitionRegistry(registry);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    @Override
    public int getOrder() {
        return order;
    }

    public void refreshAll() {
        super.destroy();
    }

    public void setOrder(int order) {
        this.order = order;
    }

    private void eagerlyInitialize() {
        for (String name : this.context.getBeanDefinitionNames()) {
            BeanDefinition definition = this.registry.getBeanDefinition(name);
            if (this.getName().equals(definition.getScope())
                && !definition.isLazyInit()) {
                Object bean = this.context.getBean(name);
                if (bean != null) {
                    bean.getClass();
                }
            }
        }
    }

}
