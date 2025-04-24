package br.com.medika.effecti.services;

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

}
