package br.com.medika.effecti.services;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import br.com.medika.effecti.entities.Anexos;
import br.com.medika.effecti.entities.Cabecalho;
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

	    String modalidade = licit.optString("modalidade");
	    String portal = licit.optString("portal");
	    String processo = licit.optString("processo");
	    String uf = licit.optString("uf");
	    String url = licit.optString("url");
	    String cnpj = licit.optString("cnpj");
	    String dataInicialProposta = licit.optString("dataInicialProposta");
	    String dataFinalProposta = licit.optString("dataFinalProposta");
	    String objeto = licit.optString("objeto");
	    int uasg = licit.optInt("uasg");
	    int idLicitacao = licit.optInt("idLicitacao");

	    JSONArray itensEdital = licit.getJSONArray("itensEdital");
	    List<Itens> itens = new ArrayList<>();
	    for (int i = 0; i < itensEdital.length(); i++) {
		JSONObject itemJ = itensEdital.getJSONObject(i);

		String produtoLicitado = itemJ.optString("produtoLicitado");
		String diferenciado = itemJ.optString("diferenciado");
		int item = itemJ.optInt("item");
		int quantidade = itemJ.optInt("quantidade");

		Itens ite = Itens.builder().produtoLicitado(produtoLicitado).diferenciado(diferenciado).item(item)
			.quantidade(quantidade).build();

		itens.add(ite);

	    }

	    JSONArray anexosEdital = licit.getJSONArray("anexos");
	    List<Anexos> anexos = new ArrayList<>();
	    for (int a = 0; a < anexosEdital.length(); a++) {
		JSONObject anexoJ = anexosEdital.getJSONObject(a);

		String nome = anexoJ.optString("nome");
		String urlA = anexoJ.optString("url");

		Anexos ane = Anexos.builder().nome(nome).url(urlA).build();
		anexos.add(ane);
	    }


	    Cabecalho cab = Cabecalho.builder().modalidade(modalidade).portal(portal).processo(processo).uf(uf)
		    .url(url).cnpj(cnpj).dataInicialProposta(dataInicialProposta).dataFinalProposta(dataFinalProposta)
		    .uasg(uasg).idLicitacao(idLicitacao).objeto(objeto).itens(itens).anexos(anexos).build();

	    cabecalhos.add(cab);

	}



	return cabecalhos;

    }

}
