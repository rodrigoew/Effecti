package br.com.medika.effecti.program;

import java.util.List;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.services.CrudService;
import br.com.medika.effecti.services.Instancia;
import br.com.medika.effecti.services.Util;
import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;

public class Main implements AcaoRotinaJava {

    @Override
    public void doAction(ContextoAcao ctx) throws Exception {
	String dtIni = "2025-04-22T08:30:30.502Z";
	String dtFim = "2025-04-22T18:30:30.502Z";

	int page = 0;

	String urlMetaData = Util.url(page);

	String jsonMetaData = Instancia.setJsonBody(dtIni, dtFim);

	String responseMetaData = Util.post(jsonMetaData, urlMetaData);

	page = Instancia.getMetaData(responseMetaData);

	for (int i = 0; i <= page; i++) {

	    String url = Util.url(i);

	    String json = Instancia.setJsonBody(dtIni, dtFim);

	    String response = Util.post(json, url);

	    List<Cabecalho> pregoes = Instancia.getEdital(response);

	    for (Cabecalho cab : pregoes) {
		if (cab.getIdLicitacao() == 6242080) {
		    CrudService.insLicitacaoCab(cab);
	    }
	    }

	}

	ctx.setMensagemRetorno("Licitações inseridas!!");

    }

}
