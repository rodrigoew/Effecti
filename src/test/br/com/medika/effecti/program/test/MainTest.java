package br.com.medika.effecti.program.test;

import java.sql.Connection;
import java.util.List;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.services.Instancia;
import br.com.medika.effecti.services.Util;
import br.com.medika.effecti.services.test.CrudServiceTest;
import br.com.medika.effecti.test.db.DB;

public class MainTest {

    public static void main(String[] args) throws Exception {

	Connection conn = null;
	try {
	    conn = DB.getConnectionTest();
	} catch (Exception e) {
	    e.printStackTrace();
	}

	String dtIni = "2025-05-12T00:00:00.000Z";
	String dtFim = "2025-05-12T23:59:59.000Z";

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
	    
	    for(Cabecalho cab :pregoes) {
	    		System.out.println(response);
	    }
	    

//	    CrudServiceTest.insLicitacaoCab(conn, pregoes);

	}

    }

}
