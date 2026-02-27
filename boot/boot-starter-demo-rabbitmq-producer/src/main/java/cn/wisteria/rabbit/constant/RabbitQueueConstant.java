package cn.wisteria.rabbit.constant;

public class RabbitQueueConstant {

    private RabbitQueueConstant() {
    }

    public static final String DEMO_DIRECT_EXCHANGE = "demo.direct.exchange";
    public static final String DEMO_DIRECT_EXCHANGE_QUEUE = "demo.direct.exchange.queue";
    public static final String DEMO_DIRECT_BIND_KEY = "demo.direct.key";

    public static final String DEMO_DLX_EXCHANGE = "demo.dlx.exchange";
    public static final String DEMO_DLX_EXCHANGE_QUEUE = "demo.dlx.exchange.queue";
    public static final String DEMO_DLX_BIND_KEY = "demo.dlx.key";

    public static final String DEMO_DELAYED_DIRECT_EXCHANGE = "demo.delayed.exchange";
    public static final String DEMO_DELAYED_DIRECT_EXCHANGE_QUEUE = "demo.delayed.exchange.queue";
    public static final String DEMO_DELAYED_DIRECT_BIND_KEY = "demo.delayed.key";

}
