package br.edu.utfpr.pagamento.domain;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompraEventoTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void mapsMongoIdAndIgnoresAdditionalFields() throws Exception {
        CompraEvento evento = objectMapper.readValue("""
                {
                  "id": "65f1a2b3c4d5e6f789012345",
                  "itens": [],
                  "valor": 29.99,
                  "endereco": {"cidade": "Curitiba"},
                  "status": "CRIADA"
                }
                """, CompraEvento.class);

        assertEquals("65f1a2b3c4d5e6f789012345", evento.compraId());
        assertEquals(29.99, evento.valor());
    }
}
