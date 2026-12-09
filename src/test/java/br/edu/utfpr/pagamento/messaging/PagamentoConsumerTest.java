package br.edu.utfpr.pagamento.messaging;

import br.edu.utfpr.pagamento.config.RabbitConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PagamentoConsumerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void sendsStringCompraIdInEmailPayload() throws Exception {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        PagamentoConsumer consumer = new PagamentoConsumer(rabbitTemplate, objectMapper);
        String compraId = "65f1a2b3c4d5e6f789012345";
        Message message = message("""
                {"id":"%s","itens":[],"valor":29.99,"endereco":{},"status":"CRIADA"}
                """.formatted(compraId));

        consumer.receber(message);

        var payloadCaptor = org.mockito.ArgumentCaptor.forClass(Object.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitConfig.FILA_EMAIL), payloadCaptor.capture());
        JsonNode payload = objectMapper.readTree((String) payloadCaptor.getValue());
        assertEquals(compraId, payload.get("compraId").asText());
    }

    @Test
    void setsStringCompraIdInDeadLetterHeader() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        PagamentoConsumer consumer = new PagamentoConsumer(rabbitTemplate, objectMapper);
        String compraId = "65f1a2b3c4d5e6f789012345";
        Message message = message("""
                {"id":"%s","itens":[],"valor":-1,"endereco":{},"status":"CRIADA"}
                """.formatted(compraId));

        consumer.receber(message);

        var processorCaptor = org.mockito.ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.DLX_EXCHANGE),
                eq(RabbitConfig.FILA_PAGAMENTO_DLQ),
                any(),
                processorCaptor.capture());
        Message processedMessage = processorCaptor.getValue().postProcessMessage(new Message(new byte[0]));
        assertEquals(compraId, processedMessage.getMessageProperties().getHeaders().get("x-compra-id"));
    }

    private Message message(String body) {
        return new Message(body.getBytes(java.nio.charset.StandardCharsets.UTF_8), new MessageProperties());
    }
}
