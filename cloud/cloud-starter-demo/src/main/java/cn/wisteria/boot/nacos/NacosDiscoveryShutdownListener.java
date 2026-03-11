package cn.wisteria.boot.nacos;

import jakarta.annotation.Resource;
import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;


public class NacosDiscoveryShutdownListener implements ApplicationListener<ContextClosedEvent> {

    @Resource
    private AbstractAutoServiceRegistration abstractAutoServiceRegistration;

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        abstractAutoServiceRegistration.destroy();
    }

}
