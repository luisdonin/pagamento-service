package br.edu.utfpr.pagamento.domain;

import java.util.List;

public record CompraEvento(Long compraId, double valor, List<ItemCompra> itens) {
}
