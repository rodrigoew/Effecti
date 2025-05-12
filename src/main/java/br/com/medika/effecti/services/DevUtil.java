package br.com.medika.effecti.services;

import java.sql.SQLException;
import java.util.List;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.entities.DadosParceiro;
import br.com.sankhya.modelcore.util.PesquisaCepHelper;
import br.com.sankhya.modelcore.util.PesquisaCepHelper.Endereco;

public class DevUtil {

	public static String removeMarkDown(String txt) {

		return txt.replace("<mark>", "").replace("</mark>", "").replace("<em>", "").replace("</em>", "");
	}

	public static String getConcorrencia(String txt) {

		String concorrencia = null;

		if (txt.equals("Exclusivo ME/EPP")) {
			concorrencia = "EXCLUSIVA";
		} else if (txt.equals("Não exclusivo ME/EPP")) {
			concorrencia = "PARCIAL";
		} else {
			concorrencia = "AMPLA";
		}

		return concorrencia;

	}

	public static void insertNovoParc(String cnpj) throws Exception {
		System.out.println("Entrou na busca pelo cnpj");

		String url = Util.urlDadosParc(cnpj);

		String response = Util.get(url);

		DadosParceiro dados = Instancia.instancia(response);

		List<Endereco> endereco = DevUtil.getEndereco(dados.getCep());

		if (!dados.getCep().isEmpty()) {
			try {
				CrudService.insertDados(dados, endereco);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public static List<Endereco> getEndereco(String cep) throws Exception {

		return PesquisaCepHelper.obterDadosDoCepLocal(cep);

	}

	public static Integer processaParceiros(Cabecalho cabecalho, int contadorRequisicao) throws Exception {

		System.out.println("Entoru no processa parceiros");

		final int PAUSA_APOS_REQUISICOES = 2;
		final int TEMPO_PAUSA_MS = 60 * 1000;

		int codparc = QueryService.getCodparc(cabecalho.getCnpj());

		/*
		 * if (codparc == 0) { DevUtil.insertNovoParc(cabecalho.getCnpj());
		 * 
		 * codparc = QueryService.getCodparc(cabecalho.getCnpj());
		 * 
		 * System.out.println("Antes de entrar no if de pausa, contador = " +
		 * contadorRequisicao + " valor = " + (contadorRequisicao %
		 * PAUSA_APOS_REQUISICOES)); if (contadorRequisicao % PAUSA_APOS_REQUISICOES ==
		 * 0) { System.out.println("Pausando por 60 segundos...");
		 * Thread.sleep(TEMPO_PAUSA_MS); } }
		 */

		return codparc;
	}

}
