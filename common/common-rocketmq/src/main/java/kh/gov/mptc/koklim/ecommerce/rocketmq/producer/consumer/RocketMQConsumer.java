package kh.gov.mptc.koklim.ecommerce.rocketmq.producer.consumer;


import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.springframework.core.ResolvableType;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.util.ClassUtils;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
public abstract class RocketMQConsumer<T> implements RocketMQListener<MessageExt> {

    private final JsonMapper jsonMapper;
    private final Class<T> payloadType;

    @SuppressWarnings("unchecked")
    protected RocketMQConsumer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
        this.payloadType = (Class<T>) ResolvableType
                .forClass(ClassUtils.getUserClass(getClass()))
                .as(RocketMQConsumer.class)
                .getGeneric(0)
                .resolve();
    }

    @Override
    public final void onMessage(MessageExt ext) {
        T payload = jsonMapper.readValue(ext.getBody(), payloadType);

        Message<T> message = MessageBuilder.withPayload(payload)
                .copyHeaders(ext.getProperties())                 // event-id, event-type, KEYS, TAGS...
                .setHeader(RocketMQHeaders.MESSAGE_ID, ext.getMsgId())
                .setHeader("reconsume-times", ext.getReconsumeTimes())
                .build();

        handle(message);   // throw => retry, then DLQ
    }

    protected abstract void handle(Message<T> message);

}