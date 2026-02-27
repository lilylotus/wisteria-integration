package cn.wisteria.rabbit;

import cn.wisteria.rabbit.constant.RabbitQueueConstant;
import cn.wisteria.rabbit.dto.DemoDto;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class RabbitProducerApplicationTest {

    private static final Logger log = LoggerFactory.getLogger(RabbitProducerApplicationTest.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RabbitTemplate jsonRabbitTemplate;

    @Test
    void testSendDirectMessage() throws InterruptedException {
        assertNotNull(rabbitTemplate);
        assertNotNull(jsonRabbitTemplate);

        String uuid = UUID.randomUUID().toString().replace("-", "");

        DemoDto dto = new DemoDto(System.currentTimeMillis(), uuid, LocalDateTime.now());
        // SimpleMessageConverter only supports String, byte[] and Serializable payloads
//        rabbitTemplate.convertAndSend(RabbitQueueConstant.DEMO_DIRECT_EXCHANGE, RabbitQueueConstant.DEMO_DIRECT_BIND_KEY, dto);

        CorrelationData correlationData = new CorrelationData(uuid);
        jsonRabbitTemplate.convertAndSend(RabbitQueueConstant.DEMO_DIRECT_EXCHANGE, RabbitQueueConstant.DEMO_DIRECT_BIND_KEY,
            dto, correlationData);

        log.info("发送消息 [{}]", uuid);

        Thread.sleep(2000L);
    }

    @Test
    void testSendDelayedMessage() throws InterruptedException {
        assertNotNull(rabbitTemplate);
        assertNotNull(jsonRabbitTemplate);

        final String uuid = UUID.randomUUID().toString().replace("-", "");
        DemoDto dto = new DemoDto(System.currentTimeMillis(), uuid, LocalDateTime.now());

        CorrelationData correlationData = new CorrelationData(uuid);
        jsonRabbitTemplate.convertAndSend(RabbitQueueConstant.DEMO_DELAYED_DIRECT_EXCHANGE,
            RabbitQueueConstant.DEMO_DELAYED_DIRECT_BIND_KEY,
            dto, m -> {
                MessageProperties properties = m.getMessageProperties();
                properties.setCorrelationId(uuid);
                //properties.setHeader("x-delay", 5000);
                //配置消息的过期时间 60 秒
                properties.setDelay(60000);
                return m;
            }, correlationData);

        log.info("发送消息 [{}]", uuid);

        Thread.sleep(2000L);
    }

}
