package br.com.medika.effecti.services;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.sankhya.util.JdbcUtils;

import br.com.medika.effecti.entities.Cabecalho;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.MGEModelException;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

public class QueryService {

	public static int getCodparc(String cnpj) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		int codParc = 0;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.setNamedParameter("CGC_CPF", cnpj);
			sql.appendSql("SELECT CODPARC FROM TGFPAR WHERE CGC_CPF = :CGC_CPF");

			rs = sql.executeQuery();

			if (rs.next()) {
				codParc = rs.getInt("CODPARC");
				System.out.println("CODPARC = " + codParc);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return codParc;
	}

	public static int getSiteLicit(String site) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		int codSite = 0;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.setNamedParameter("DESCRICAO", "%" + site + "%");
			sql.appendSql("SELECT NUSITE FROM AD_LICSIT WHERE DESCRICAO LIKE :DESCRICAO");

			rs = sql.executeQuery();

			if (rs.next()) {
				codSite = rs.getInt("NUSITE");

				System.out.println("CODSITE = " + codSite);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return codSite;
	}

	public static int[] getResponsavel(Cabecalho c) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		int[] resp = new int[2];

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.setNamedParameter("MODAL", "%" + c.getModalidade() + "%");
			sql.setNamedParameter("UF", "%" + c.getUf() + "%");
			sql.appendSql("SELECT TOP 1  \r\n"
					+ "CASE WHEN (:MODAL LIKE '%DISPENSA%' OR :MODAL LIKE '%COTA��O%') THEN 9204 ELSE USU.CODVEND END AS CODVEND,\r\n"
					+ "CASE WHEN (:MODAL LIKE '%DISPENSA%' OR :MODAL LIKE '%COTA��O%') THEN 9204 ELSE USU.CODUSU END AS CODUSU\r\n"
					+ "FROM AD_TGFVRE VRE\r\n" + "JOIN TSIREG REG ON REG.CODREG = VRE.CODREG\r\n"
					+ "JOIN TSIUFS UF ON UF.CODUF = REG.AD_UF\r\n"
					+ "JOIN TSIUSU USU ON USU.CODVEND = VRE.CODVEND AND USU.DTLIMACESSO IS NULL\r\n"
					+ "WHERE UF.UF = :UF\r\n" + "AND VRE.CODVEND BETWEEN 9201 AND 9203");

			rs = sql.executeQuery();

			if (rs.next()) {
				resp[0] = rs.getInt("CODVEND");
				resp[1] = rs.getInt("CODUSU");

				System.out.println("RESP = " + resp);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return resp;
	}

	public static String getModalidade(String modal) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		String nuModal = null;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.setNamedParameter("DESCRICAO", "%" + modal + "%");
			sql.appendSql("SELECT NUMODALIDADE FROM AD_LICMOD WHERE DESCRICAO LIKE :DESCRICAO");

			rs = sql.executeQuery();

			if (rs.next()) {
				nuModal = rs.getString("NUMODALIDADE");

				System.out.println("NUMODAL = " + nuModal);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return nuModal;
	}

	public static int getCodUf(String uf) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		int codUf = 0;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.setNamedParameter("UF", "%" + uf + "%");
			sql.appendSql("SELECT CODUF FROM TSIUFS WHERE UF LIKE :UF");

			rs = sql.executeQuery();

			if (rs.next()) {
				codUf = rs.getInt("CODUF");

				System.out.println("CODUF = " + codUf);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return codUf;
	}

	public static int getNulicit() throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		int nuLicit = 0;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.appendSql("SELECT MAX(NULICIT)+1 AS NULICIT FROM AD_LICIT");

			rs = sql.executeQuery();

			if (rs.next()) {
				nuLicit = rs.getInt("NULICIT");

				System.out.println("NULICIT = " + nuLicit);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return nuLicit;
	}
	
	public static boolean verificaRegistro(String uasg, String nupregao) throws SQLException, MGEModelException {

		JdbcWrapper jdbc = null;
		NativeSql sql = null;
		ResultSet rs = null;
		SessionHandle hnd = null;

		boolean cadastrado = false;

		try {
			hnd = JapeSession.open();
			hnd.setFindersMaxRows(-1);
			EntityFacade entity = EntityFacadeFactory.getDWFFacade();
			jdbc = entity.getJdbcWrapper();
			jdbc.openSession();

			sql = new NativeSql(jdbc);

			sql.appendSql("SELECT 1 FROM AD_LICIT WHERE UASG = :UASG AND NUPREGAO = :NUPREGAO");
			
			sql.setNamedParameter("UASG", uasg);
			sql.setNamedParameter("NUPREGAO", nupregao);

			rs = sql.executeQuery();
			
			int registro = 0;
			if (rs.next()) {
				registro = rs.getInt(1);
			}
			
			if(registro == 1) {
				cadastrado = true;
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcUtils.closeResultSet(rs);
			NativeSql.releaseResources(sql);
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);

		}

		return cadastrado;
	}

}
