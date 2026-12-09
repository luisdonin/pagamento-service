package br.edu.utfpr.pagamento.domain;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompraEvento(@JsonAlias("id") String compraId, double valor, List<ItemCompra> itens) {
}
