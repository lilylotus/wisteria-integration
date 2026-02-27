package cn.wisteria.boot.nacos;

import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

public class NacosDiscoveryShutdownListener implements ApplicationListener<ContextClosedEvent> {

    @Resource
    private AbstractAutoServiceRegistration abstractAutoServiceRegistration;

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        abstractAutoServiceRegistration.destroy();
    }

}
