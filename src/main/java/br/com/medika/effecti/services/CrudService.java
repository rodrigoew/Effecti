package br.com.medika.effecti.services;

import java.sql.SQLException;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.MGEModelException;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

public class CrudService {

    public static void insLicitacaoCab(Cabecalho c) throws SQLException, MGEModelException {

	int codParc = QueryService.getCodparc(c.getCnpj());
	
	int codSite = QueryService.getSiteLicit(c.getPortal());
	
	int codUf = QueryService.getCodUf(c.getUf());
	
	String nuModalidade = QueryService.getModalidade(c.getModalidade());
	
	int[] resp = QueryService.getResponsavel(c);
	
	int nuLicit = QueryService.getNulicit();
	
	JapeSession.SessionHandle hnd = null;
	JdbcWrapper jdbc = null;

	try {
	    hnd = JapeSession.open();
	    jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
	    jdbc.openSession();

	    NativeSql upd = new NativeSql(jdbc);

	    upd.setNamedParameter("NULICIT", nuLicit);
	    upd.setNamedParameter("CODPARC", codParc);
	    upd.setNamedParameter("NUPREGAO", c.getProcesso());
	    upd.setNamedParameter("SITEPART", codSite);
	    upd.setNamedParameter("SITEPROSP", 56);
	    upd.setNamedParameter("DTVIG", c.getDataFinalProposta());
	    upd.setNamedParameter("CODUSURESP", resp[1]);
	    upd.setNamedParameter("MODAL", nuModalidade);
	    upd.setNamedParameter("CODVEND", resp[0]);
	    upd.setNamedParameter("OBSERVACAO", c.getObjeto());
	    upd.setNamedParameter("CODUF", codUf);
	    upd.setNamedParameter("LINK", c.getUrl());


	    upd.executeUpdate(
		    "INSERT INTO AD_LICIT\r\n"
			    + "(NULICIT, CODPARC, NUPREGAO, SITEPART, SITEPROSP, DTPART, DTVIG, CODUSURESP, CODUSUINC, DTINC, MODAL, CODVEND, OBSERVACAO, LINK, CODUF, DTPROSEDIT)\r\n"
			    + "VALUES(:NULICIT, :CODPARC, :NUPREGAO, :SITEPART, :SITEPROSP, DATEADD(YY, 1, :DTVIG), :DTVIG, :CODUSURESP, 0, GETDATE(), :MODAL, :CODVEND, :OBSERVACAO, :LINK, :CODUF, GETDATE());");
	    upd.setReuseStatements(true);


//	    insLicitacaoIte(c.getItens(), nuLicit);


	} catch (Exception e) {
	    MGEModelException.throwMe(e);
	} finally {
	    JdbcWrapper.closeSession(jdbc);
	    JapeSession.close(hnd);
	}
    }

//    public static void insLicitacaoIte(List<Itens> ite, Integer nuLicit) throws SQLException, MGEModelException {
//
//	
//	System.out.println("ITENS = " + ite.toString());
//
//	JapeSession.SessionHandle hnd = null;
//	JdbcWrapper jdbc = null;
//
//	try {
//	    hnd = JapeSession.open();
//	    jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
//	    jdbc.openSession();
//
//	    NativeSql upd = new NativeSql(jdbc);
//
//	    for (int i = 0; i < ite.size(); i++) {
//		
//		String concorrencia = DevUtil.getConcorrencia(ite.get(i).getDiferenciado());
//
//		int seq = i + 1;
//
//		upd.setNamedParameter("NULICIT", nuLicit);
//		upd.setNamedParameter("SEQUENCIA", seq);
//		upd.setNamedParameter("ITEMEDITAL", ite.get(i).getItem());
//		upd.setNamedParameter("QTDG", ite.get(i).getQuantidade());
//		upd.setNamedParameter("DESCRPRODPARC", DevUtil.removeMarkDown(ite.get(i).getProdutoLicitado()));
//		upd.setNamedParameter("CONCORRENCIA", concorrencia);
//
//		System.out.println("NULICIT = " + nuLicit);
//		System.out.println("SEQUENCIA = " + seq);
//		System.out.println("ITENS = " + ite.get(i));
//
//		upd.executeUpdate(
//			"INSERT INTO AD_LICITPROD (NULICIT, SEQUENCIA, ITEMEDITAL,QTDG, DTINC, CODUSUINC, DESCRPRODPARC, CONCORRENCIA)\r\n"
//			+ "VALUES(:NULICIT, :SEQUENCIA, :ITEMEDITAL, :QTDG, GETDATE(), 0, :DESCRPRODPARC, :CONCORRENCIA);");
//
//		upd.setReuseStatements(true);
//	    }
//
//
//	} catch (Exception e) {
//	    MGEModelException.throwMe(e);
//	} finally {
//	    JdbcWrapper.closeSession(jdbc);
//	    JapeSession.close(hnd);
//	}
//
//	System.out.println("Itens inseridos");
//    }

}
