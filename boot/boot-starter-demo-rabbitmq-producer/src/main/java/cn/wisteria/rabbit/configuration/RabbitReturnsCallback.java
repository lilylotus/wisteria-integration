package cn.wisteria.rabbit.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

public class RabbitReturnsCallback implements RabbitTemplate.ReturnsCallback {

    private static final Logger log = LoggerFactory.getLogger(RabbitReturnsCallback.class);

    @Override
    public void returnedMessage(ReturnedMessage message) {
        String msg = new String(message.getMessage().getBody());
        log.error("消息无法路由: exchange={}, routingKey={}, msg={}",
            message.getExchange(), message.getRoutingKey(), msg);
    }

}
