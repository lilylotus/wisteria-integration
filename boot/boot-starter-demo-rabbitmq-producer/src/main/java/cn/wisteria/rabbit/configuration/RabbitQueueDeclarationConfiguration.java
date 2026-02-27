package cn.wisteria.rabbit.configuration;

import cn.wisteria.rabbit.constant.RabbitQueueConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class RabbitQueueDeclarationConfiguration {

    @Bean
    public DirectExchange demoDirectExchange() {
        return new DirectExchange(RabbitQueueConstant.DEMO_DIRECT_EXCHANGE);
    }

    @Bean
    public Queue demoDirectQueue() {
        return new Queue(RabbitQueueConstant.DEMO_DIRECT_EXCHANGE_QUEUE);
    }

    @Bean
    public Binding demoBinding() {
        return BindingBuilder.bind(demoDirectQueue())
            .to(demoDirectExchange())
            .with(RabbitQueueConstant.DEMO_DIRECT_BIND_KEY);
    }

    /* DLX 队列 + 延迟 */
    @Bean
    public DirectExchange demoDlxExchange() {
        return new DirectExchange(RabbitQueueConstant.DEMO_DLX_EXCHANGE);
    }

    @Bean
    public Queue demoDlxQueue() {
        return new Queue(RabbitQueueConstant.DEMO_DLX_EXCHANGE_QUEUE);
    }

    @Bean
    public Binding demoDlxBinding() {
        return BindingBuilder.bind(demoDlxQueue())
            .to(demoDlxExchange())
            .with(RabbitQueueConstant.DEMO_DLX_BIND_KEY);
    }

    @Bean
    public CustomExchange demoDelayedDirectExchange() {
        Map<String, Object> args = new HashMap<>(4);
        args.put("x-delayed-type", "direct");
        return new CustomExchange(RabbitQueueConstant.DEMO_DELAYED_DIRECT_EXCHANGE,
            "x-delayed-message", true, false, args);
    }

    @Bean
    public Queue demoDelayedQueue() {
        Map<String, Object> args = new HashMap<>(4);
        // 当消息变成死信时，投递到哪个 Exchange
        args.put("x-dead-letter-exchange", RabbitQueueConstant.DEMO_DLX_EXCHANGE);
        // 投递时使用哪个 Routing Key (如果不设置，则使用消息原始的 Routing Key)
        args.put("x-dead-letter-routing-key", RabbitQueueConstant.DEMO_DLX_BIND_KEY);
        return new Queue(RabbitQueueConstant.DEMO_DELAYED_DIRECT_EXCHANGE_QUEUE, true, false, false, args);
    }

    @Bean
    public Binding demoDelayedBinding() {
        return BindingBuilder.bind(demoDelayedQueue())
            .to(demoDelayedDirectExchange())
            .with(RabbitQueueConstant.DEMO_DELAYED_DIRECT_BIND_KEY)
            .noargs();
    }

}
