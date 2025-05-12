package br.com.medika.effecti.program;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.services.CrudService;
import br.com.medika.effecti.services.Instancia;
import br.com.medika.effecti.services.Util;
import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.modelcore.MGEModelException;

public class ActionButton implements AcaoRotinaJava {

	@Override
	public void doAction(ContextoAcao arg0) throws Exception {

	System.out.println("Inicio insercao");

    // Data atual (hoje)
    LocalDate hoje = LocalDate.now();
    
    // Início do dia (00:00:00.000)
    LocalDateTime inicioDoDia = hoje.atStartOfDay();
    String dtIni = inicioDoDia.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);
    
    // Fim do dia (23:59:59.999)
    LocalDateTime fimDoDia = hoje.atTime(23, 59, 59, 999000000);
    String dtFim = fimDoDia.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT);

	int page = 0;

	String urlMetaData = Util.url(page);

	String jsonMetaData = Instancia.setJsonBody(dtIni, dtFim);

	String responseMetaData= null;
	try {
		responseMetaData = Util.post(jsonMetaData, urlMetaData);
	} catch (IOException e) {
		e.printStackTrace();
	}

	page = Instancia.getMetaData(responseMetaData);

	for (int i = 0; i <= page; i++) {

	    String url = Util.url(i);

	    String json = Instancia.setJsonBody(dtIni, dtFim);

	    String response = null;
		try {
			response = Util.post(json, url);
		} catch (IOException e) {
			e.printStackTrace();
		}

	    List<Cabecalho> pregoes = Instancia.getEdital(response);

	    try {
			CrudService.insLicitacaoCab(pregoes);
		} catch (SQLException | MGEModelException e) {
			e.printStackTrace();
		}

	}
	System.out.println("Fim insercao");

    }


}
