package com.TareaFinal.DesarrolloCloudNative.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Nombres de los componentes de la cola
    public static final String QUEUE_NAME = "cursos.inscripcion.queue";
    public static final String EXCHANGE_NAME = "cursos.exchange";
    public static final String ROUTING_KEY = "cursos.inscripcion.routingkey";

    // 1. Definir la cola (Duradera para que no se borre si se cae el servidor)
    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }

    // 2. Definir el Exchange (Direct para enrutamiento preciso por Routing Key)
    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    // 3. Vincular (Binding) la cola con el Exchange usando la Routing Key
    @Bean
    public Binding binding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }

    // 4. Convertidor indispensable para enviar y recibir datos en formato JSON automáticamente
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // 5. Configurar el RabbitTemplate para que use el convertidor JSON
    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}