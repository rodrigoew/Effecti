package br.com.medika.effecti.services;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.sankhya.util.JdbcUtils;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.medika.effecti.entities.DadosParceiro;
import br.com.medika.effecti.entities.Itens;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.MGEModelException;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;
import br.com.sankhya.modelcore.util.PesquisaCepHelper.Endereco;

public class CrudService {

    public static void insLicitacaoCab(List<Cabecalho> cabecalhos) throws SQLException, MGEModelException {
        SessionHandle hnd = null;
        JdbcWrapper jdbc = null;

        try {
            hnd = JapeSession.open();
            jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
            jdbc.openSession();

            for (Cabecalho cab : cabecalhos) {

                Integer nuLicit = QueryService.getNulicit();

                inserirCabecalho(jdbc, cab, nuLicit);

                excluirItens(jdbc, nuLicit);

                insLicitacaoIteInterno(jdbc, cab.getItens(), nuLicit);

                System.out.println("LICITACAO INSERIDA: " + nuLicit);
            }

        } catch (Exception e) {
            MGEModelException.throwMe(e);
        } finally {
            JdbcWrapper.closeSession(jdbc);
            JapeSession.close(hnd);
        }
    }

    private static void inserirCabecalho(JdbcWrapper jdbc, Cabecalho cab, Integer nuLicit) throws Exception {

        NativeSql sql = new NativeSql(jdbc);

        sql.setNamedParameter("NULICIT", nuLicit);
        sql.setNamedParameter("OBSERVACAO", cab.getObjeto());

        sql.executeUpdate(
            "INSERT INTO AD_LICIT (NULICIT, OBSERVACAO, DTINC) VALUES (:NULICIT, :OBSERVACAO, GETDATE())"
        );
    }

    private static void excluirItens(JdbcWrapper jdbc, Integer nuLicit) throws Exception {
        NativeSql sql = new NativeSql(jdbc);
        sql.setNamedParameter("NULICIT", nuLicit);
        sql.executeUpdate("DELETE FROM AD_LICITPROD WHERE NULICIT = :NULICIT");
    }

    private static void insLicitacaoIteInterno(JdbcWrapper jdbc, List<Itens> itens, Integer nuLicit) throws Exception {

        NativeSql sql = new NativeSql(jdbc);

        for (int i = 0; i < itens.size(); i++) {

            Itens item = itens.get(i);

            int codProd;

            try {
                codProd = DevUtil.getDePara(item);
            } catch (Exception e) {
                codProd = 0;
            }

            sql.setNamedParameter("NULICIT", nuLicit);
            sql.setNamedParameter("SEQUENCIA", i + 1);
            sql.setNamedParameter("ITEMEDITAL", item.getItem());
            sql.setNamedParameter("QTDG", item.getQuantidade());
            sql.setNamedParameter("DESCRPRODPARC", item.getProdutoLicitado());
            sql.setNamedParameter("CODPROD", codProd);

            sql.executeUpdate(
                "INSERT INTO AD_LICITPROD " +
                "(NULICIT, SEQUENCIA, ITEMEDITAL, QTDG, DESCRPRODPARC, CODPROD, CODPRODOLD) " +
                "VALUES (:NULICIT, :SEQUENCIA, :ITEMEDITAL, :QTDG, :DESCRPRODPARC, :CODPROD, :CODPROD)"
            );
        }
    }
}