package br.com.medika.effecti.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Itens {

    private String produtoLicitado;
    private Integer item;
    private String diferenciado;
    private Integer quantidade;
}
