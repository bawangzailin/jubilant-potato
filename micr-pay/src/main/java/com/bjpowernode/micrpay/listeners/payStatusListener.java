package com.bjpowernode.micrpay.listeners;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class payStatusListener {



    @RabbitListener(bindings = @QueueBinding(
            value=@Queue(name="mark.order.pay.queue",durable = "true"),
            exchange = @Exchange(name="pay.topic",type= ExchangeTypes.TOPIC),
            key="pay.success"
    ))
    public void listenOrderPay(String orderId){
        //标记订单状态为已支付
        
    }
}
