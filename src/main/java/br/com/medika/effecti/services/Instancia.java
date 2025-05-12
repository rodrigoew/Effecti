package br.com.medika.effecti.services;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;

import br.com.medika.effecti.entities.Anexos;
import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.entities.DadosParceiro;
import br.com.medika.effecti.entities.Itens;

public class Instancia {

	public static String setJsonBody(String dtBegin, String dtEnd) {

		JSONObject json = new JSONObject();

		json.put("begin", dtBegin);
		json.put("end", dtEnd);

		return json.toString();

	}

	public static int getMetaData(String response) {

		JSONObject json = new JSONObject(response);
		JSONObject metadata = json.getJSONObject("_metadata");

		return metadata.optInt("total_paginas");

	}

	public static List<Cabecalho> getEdital(String response) {
	    List<Cabecalho> cabecalhos = new ArrayList<>();
	    JSONObject json = new JSONObject(response);
	    JSONArray licitacoes = json.getJSONArray("licitacoes");

	    for (int c = 0; c < licitacoes.length(); c++) {
	        JSONObject licit = licitacoes.getJSONObject(c);

	        // Tratamento seguro para uasg (Long)
	        Long uasg = null;
	        try {
	            if (licit.has("uasg")) {
	                Object uasgValue = licit.get("uasg");
	                if (uasgValue instanceof Number) {
	                    uasg = ((Number) uasgValue).longValue();
	                } else if (uasgValue instanceof String) {
	                    uasg = Long.parseLong((String) uasgValue);
	                }
	            }
	        } catch (NumberFormatException e) {
	            System.err.println("Erro ao converter uasg para Long: " + e.getMessage());
	            // Você pode optar por definir um valor padrão ou continuar com null
	            // uasg = 0L; // Valor padrão alternativo
	        }

	        // Construção do objeto Cabecalho
	        Cabecalho cab = Cabecalho.builder()
	            .modalidade(licit.optString("modalidade"))
	            .portal(licit.optString("portal"))
	            .uasg(uasg)
	            .processo(licit.optString("processo"))
	            .uf(licit.optString("uf"))
	            .url(licit.optString("url"))
	            .cnpj(licit.optString("cnpj"))
	            .idLicitacao(licit.optInt("idLicitacao"))
	            .dataInicialProposta(licit.optString("dataInicialProposta"))
	            .dataFinalProposta(licit.optString("dataFinalProposta"))
	            .objeto(licit.optString("objeto"))
	            .unidadeGestora(licit.optString("unidadeGestora"))
	            .build();

	        // Processamento dos itens do edital
	        if (licit.has("itensEdital")) {
	            JSONArray itensEdital = licit.getJSONArray("itensEdital");
	            List<Itens> itens = new ArrayList<>();
	            for (int i = 0; i < itensEdital.length(); i++) {
	                JSONObject itemJ = itensEdital.getJSONObject(i);
	                Itens ite = Itens.builder()
	                    .produtoLicitado(itemJ.optString("produtoLicitado"))
	                    .diferenciado(itemJ.optString("diferenciado"))
	                    .item(itemJ.optInt("item"))
	                    .quantidade(itemJ.optInt("quantidade"))
	                    .build();
	                itens.add(ite);
	            }
	            cab.setItens(itens);
	        }

	        // Processamento dos anexos
	        if (licit.has("anexos")) {
	            JSONArray anexosEdital = licit.getJSONArray("anexos");
	            List<Anexos> anexos = new ArrayList<>();
	            for (int a = 0; a < anexosEdital.length(); a++) {
	                JSONObject anexoJ = anexosEdital.getJSONObject(a);
	                Anexos ane = Anexos.builder()
	                    .nome(anexoJ.optString("nome"))
	                    .url(anexoJ.optString("url"))
	                    .build();
	                anexos.add(ane);
	            }
	            cab.setAnexos(anexos);
	        }

	        cabecalhos.add(cab);
	    }

	    return cabecalhos;
	}
	public static DadosParceiro instancia(String response) {

		JSONObject json = new JSONObject(response);

		JSONObject estabelecimento = json.getJSONObject("estabelecimento");

		String nomeParc = estabelecimento.optString("nome_fantasia");
		String razaoSocial = estabelecimento.optString("razao_social");
		String cnpj = estabelecimento.getString("cnpj");
		String dtFundacao = json.optString("data_situacao_cadastral");
		String email = json.optString("email");
		String cep = estabelecimento.optString("cep");
		String numero = estabelecimento.optString("numero");
		String complemento = estabelecimento.optString("complemento");

		String telefone = Optional.ofNullable(estabelecimento.optString("ddd1")).map(ddd -> ddd + estabelecimento.optString("telefone1")).orElseGet(() -> {
			String ddd2 = estabelecimento.optString("ddd2");
			String numero2 = estabelecimento.optString("telefone2");
			return ddd2 != null ? ddd2 + numero2 : null;
		});

		return new DadosParceiro(cnpj, razaoSocial, nomeParc, dtFundacao, cep, numero, complemento, telefone, email, "S", "J", null);

	}

}
