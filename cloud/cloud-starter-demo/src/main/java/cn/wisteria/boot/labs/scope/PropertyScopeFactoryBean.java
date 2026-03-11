package cn.wisteria.boot.labs.scope;

import com.alibaba.nacos.common.utils.JacksonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.FactoryBean;

import java.util.concurrent.atomic.AtomicBoolean;

public class PropertyScopeFactoryBean implements FactoryBean<Object> {

    private static final Logger log = LoggerFactory.getLogger(PropertyScopeFactoryBean.class);

    private final AtomicBoolean init = new AtomicBoolean(false);

    private final Class<?> beanClass;

    private Object instance;

    public PropertyScopeFactoryBean(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    @Override
    public Object getObject() {
        String json = PropertyScopeHolder.getPropertyBeanJson(beanClass.getName());
        log.info("property factory bean [{}] [{}]", beanClass.getName(), json);
        if (null == json) {
            return BeanUtils.instantiateClass(beanClass);
        } else {
            return JacksonUtils.toObj(json, beanClass);
        }
    }

    public Object getObject2() {
        if (init.get()) {
            return instance;
        }
        String json = PropertyScopeHolder.getPropertyBeanJson(beanClass.getName());
        log.error("property factory bean [{}] [{}]", beanClass.getName(), json);
//        System.out.printf("property factory bean [%s] [%s]%n", beanClass.getName(), json);
        if (null == json) {
            instance = BeanUtils.instantiateClass(beanClass);
        } else {
            // json convert object
            instance = JacksonUtils.toObj(json, beanClass);
        }
        init.compareAndSet(false, true);
        return instance;
    }

    @Override
    public Class<?> getObjectType() {
        return beanClass;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

}
