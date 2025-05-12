package br.com.medika.effecti.services;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.StringRequestEntity;

public class Util {

    public static final String AUTH = "eyJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJodHRwOi8vbG9jYWxob3N0OjgwODAvIiwiYXVkIjpbImh0dHA6Ly9sb2NhbC5hcGkuZWZmZWN0aS5jb20uYnIiLCJodHRwOi8vbG9jYWxob3N0OjMwMDAiXSwic3ViIjoxNzQ0NzQxNzQ4MjA5LCJjb21wYW55Ijo1MDIzMiwicHJvZmlsZXMiOls2MzkxLDY0NDNdfQ.CqVLs0cGyS9o6gPB8yq5HMukvhd4SFT8Kc42HfMrgnc";

    public static String urlDadosParc(String cnpj) {
	return "https://publica.cnpj.ws/cnpj/" + cnpj;
    }

    public static String url(Integer page) {
	return "https://mdw.minha.effecti.com.br/api-integracao/v1/aviso/licitacao?page=" + page;
    }

    public static String post(String typeBody, String url) throws IOException {
	HttpClient client = new HttpClient();
	PostMethod postMethod = new PostMethod(url);

	try {
	    StringRequestEntity requestEntity = new StringRequestEntity(typeBody, "application/json", "UTF-8");
	    postMethod.setRequestEntity(requestEntity);
	    postMethod.setRequestHeader("Authorization", AUTH);

	    int statusCode = client.executeMethod(postMethod);

	    InputStream inputStream = postMethod.getResponseBodyAsStream();
	    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
	    StringBuilder responseBuilder = new StringBuilder();
	    String line;

	    while ((line = reader.readLine()) != null) {
		responseBuilder.append(line);
	    }
	    reader.close();

	    String responseBody = responseBuilder.toString();

	    if (statusCode == 200 || statusCode == 201) {
		return responseBody;
	    } else {
		throw new IOException("Falha na requisi��o. C�digo de status: " + statusCode + " " + responseBody);
	    }
	} finally {
	    postMethod.releaseConnection();
	}
    }

    public static String get(String url) throws IOException {

	HttpClient client = new HttpClient();
	GetMethod getMethod = new GetMethod(url);

	System.out.println(url);

	try {
	    int statusCode = client.executeMethod(getMethod);

	    if (statusCode == 200 || statusCode == 401) {
		InputStream inputStream = getMethod.getResponseBodyAsStream();
		BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
		StringBuilder responseBuilder = new StringBuilder();
		String line;

		while ((line = reader.readLine()) != null) {
		    responseBuilder.append(line);
		}
		reader.close();

		String responseBody = responseBuilder.toString();

		System.out.println(responseBody);

		return responseBody;
	    } else {
		throw new IOException("Falha na requisição. Código de status: " + statusCode);
	    }
	} finally {
	    getMethod.releaseConnection();
	}
    }

}
