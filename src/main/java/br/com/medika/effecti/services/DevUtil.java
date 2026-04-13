package br.com.medika.effecti.services;

import java.util.List;

import br.com.medika.effecti.entities.Itens;
import redis.clients.jedis.*;
import redis.clients.jedis.search.Document;
import redis.clients.jedis.search.Query;

public class DevUtil {

    public static int getDePara(Itens item) {

        try {

            String descricao = item.getProdutoLicitado();

            DefaultJedisClientConfig config = DefaultJedisClientConfig.builder()
                    .password("SUA_SENHA")
                    .build();

            JedisPooled jedis = new JedisPooled("SEU_HOST", 6379, config);

            Query query = new Query(descricao).returnFields("codprod");

            List<Document> docs = jedis.ftSearch("portal_vss", query).getDocuments();

            if (docs != null && !docs.isEmpty()) {
                return Integer.parseInt(docs.get(0).getId());
            }

        } catch (Exception e) {
            System.out.println("ERRO REDIS - IGNORADO");
            e.printStackTrace();
        }

        return 0;
    }
}