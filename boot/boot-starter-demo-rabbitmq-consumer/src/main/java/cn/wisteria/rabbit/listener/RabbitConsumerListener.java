package cn.wisteria.rabbit.listener;

import cn.wisteria.rabbit.dto.DemoDto;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * basicAck(deliveryTag, false)：确认当前消息。
 * <p>
 * basicNack(deliveryTag, false, true)：拒绝消息并重新入队。
 * <p>
 * basicReject(deliveryTag, false)：拒绝消息并丢弃，不重试。
 * <p>
 * 如果消费消息时间很长，可以考虑设置 prefetch 限制，防止一次性拉太多消息
 */
@Component
public class RabbitConsumerListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitConsumerListener.class);

    @RabbitListener(queues = {"demo.direct.exchange.queue"},
        errorHandler = "rabbitListenerErrorHandler",
        containerFactory = "rabbitListenerContainerFactoryJson")
    public void demoDirectQueueJsonConsumer(@Payload DemoDto data, Message message, Channel channel) throws IOException {
        MessageProperties properties = message.getMessageProperties();
        String correlationId = message.getMessageProperties().getHeader("spring_returned_message_correlation");
        long deliveryTag = properties.getDeliveryTag();
        log.info("接受 direct 消息 deliveryTag [{}] correlationId [{}] ->  [{}]", deliveryTag, correlationId, data);
        try {
            // 手动ACK
            channel.basicAck(deliveryTag, true);
        } catch (Exception e) {
            // 出现异常 → 丢弃（不可重试），拒绝并不重新入队
            channel.basicReject(deliveryTag, false);
            // 业务异常 → 进入重试 / DLQ，拒绝并重新入队（可选）
            // channel.basicNack(deliveryTag, false, false);
        }
    }

    //@RabbitListener(queues = {"demo.direct.exchange.queue"}, errorHandler = "rabbitListenerErrorHandler")
    public void demoDirectQueueBodyConsumer(Message message, Channel channel) throws IOException {
        MessageProperties properties = message.getMessageProperties();
        String correlationId = message.getMessageProperties().getHeader("spring_returned_message_correlation");
        long deliveryTag = properties.getDeliveryTag();
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("接受 direct 消息 deliveryTag [{}] correlationId [{}] ->  [{}]", deliveryTag, correlationId, body);
        try {
            // 手动ACK
            channel.basicAck(deliveryTag, true);
        } catch (Exception e) {
            // 出现异常 → 丢弃（不可重试），拒绝并不重新入队
            channel.basicReject(deliveryTag, false);
            // 业务异常 → 进入重试 / DLQ，拒绝并重新入队（可选）
            // channel.basicNack(deliveryTag, false, false);
        }
    }

    @RabbitListener(queues = {"demo.delayed.exchange.queue"},
        errorHandler = "rabbitListenerErrorHandler",
        containerFactory = "rabbitListenerContainerFactoryJson")
    public void demoDelayedQueueBodyConsumer(@Payload DemoDto data,Message message, Channel channel) throws IOException {
        MessageProperties properties = message.getMessageProperties();
        String correlationId = message.getMessageProperties().getHeader("spring_returned_message_correlation");
        long deliveryTag = properties.getDeliveryTag();
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("接受 delayed 消息 deliveryTag [{}] correlationId [{}] ->  [{}]", deliveryTag, correlationId, data);
        // 拒绝并重新入队
//        channel.basicNack(deliveryTag, false, false);
        channel.basicReject(deliveryTag, false);
        /*try {
            // 手动ACK
            channel.basicAck(deliveryTag, true);
        } catch (Exception e) {
            // 出现异常 → 丢弃（不可重试），拒绝并不重新入队
            channel.basicReject(deliveryTag, false);
            // 业务异常 → 进入重试 / DLQ，拒绝并重新入队（可选）
            // channel.basicNack(deliveryTag, false, false);
        }*/
    }

}
