package cn.wisteria.rabbit.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {

    /* ========== JSON 序列化 ========== */

    /**
     * RabbitTemplate 使用 JSON
     * 异常处理
     * 异常阶段：应用 → RabbitTemplate → Exchange → Queue → Consumer
     * Producer → Broker ： 网络异常、RabbitMQ down
     * Exchange → Queue ：routing key 不存在
     * Queue → Consumer ：消费异常（另说）
     * <p>
     * 企业级可靠消息架构:
     * 业务服务 → DB事务 → 消息表 → MQ发送服务 → MQ
     *                                 ↓
     *                           ConfirmCallback
     */
    @Bean
    public RabbitTemplate jsonRabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        template.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));

        // ConfirmCallback：消息是否到达 Broker
        template.setConfirmCallback(new RabbitConfirmCallback());
        // ReturnCallback：消息无法路由到 Queue
        template.setReturnsCallback(new RabbitReturnsCallback());
        // ReturnCallback 默认不生效
        template.setMandatory(true);

        return template;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        // ConfirmCallback：消息是否到达 Broker
        template.setConfirmCallback(new RabbitConfirmCallback());
        // ReturnCallback：消息无法路由到 Queue
        template.setReturnsCallback(new RabbitReturnsCallback());
        // ReturnCallback 默认不生效
        template.setMandatory(true);
        return template;
    }

}
