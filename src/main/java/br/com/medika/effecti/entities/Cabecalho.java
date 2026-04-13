package br.com.medika.effecti.entities;

import java.util.ArrayList;
import java.util.List;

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
public class Cabecalho {

    private String modalidade;
    private String portal;
    private String uasg;
    private String processo;
    private String uf;
    private String url;
    private String cnpj;
    private Integer idLicitacao;
    private String dataInicialProposta;
    private String dataFinalProposta;
    private String objeto;
    private String unidadeGestora;
    
    @Builder.Default
    private List<Itens> itens = new ArrayList<>();

    @Builder.Default
    private List<Anexos> anexos = new ArrayList<>();

}
