package br.com.medika.effecti.services;

import java.sql.CallableStatement;
import java.sql.SQLException;
import java.util.List;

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

	public static void insLicitacaoCab(List<Cabecalho> cab) throws SQLException, MGEModelException {

		JapeSession.SessionHandle hnd = null;
		JdbcWrapper jdbc = null;

		try {
			hnd = JapeSession.open();
			jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
			jdbc.openSession();

			NativeSql upd = new NativeSql(jdbc);

			for (int i = 0; i < cab.size(); i++) {

				if(!QueryService.verificaRegistro(String.valueOf(cab.get(i).getUasg()), cab.get(i).getProcesso())) {
					
				int nuLicit = QueryService.getNulicit();

				int interador = i+1;
				Integer codParc = null;
				if (!cab.get(i).getCnpj().isEmpty() || cab.get(i).getCnpj() != null
						|| cab.get(i).getCnpj().length() != 0) {
					codParc = DevUtil.processaParceiros(cab.get(i), interador);
				}

				int codSite = QueryService.getSiteLicit(cab.get(i).getPortal());

				int codUf = QueryService.getCodUf(cab.get(i).getUf());

				String nuModalidade = QueryService.getModalidade(cab.get(i).getModalidade());

				int[] resp = QueryService.getResponsavel(cab.get(i));

				upd.setNamedParameter("NULICIT", nuLicit);
				upd.setNamedParameter("CODPARC", codParc);
				upd.setNamedParameter("NUPREGAO", cab.get(i).getProcesso());
				upd.setNamedParameter("SITEPART", codSite);
				upd.setNamedParameter("SITEPROSP", 56);
				upd.setNamedParameter("DTVIG", cab.get(i).getDataFinalProposta());
				upd.setNamedParameter("CODUSURESP", resp[1]);
				upd.setNamedParameter("MODAL", nuModalidade);
				upd.setNamedParameter("CODVEND", resp[0]);
				upd.setNamedParameter("OBSERVACAO", cab.get(i).getObjeto());
				upd.setNamedParameter("CODUF", codUf);
				upd.setNamedParameter("LINK", cab.get(i).getUrl());
				upd.setNamedParameter("NUPREGAO", cab.get(i).getProcesso());
				upd.setNamedParameter("UASG", cab.get(i).getUasg());
				upd.setNamedParameter("CGC_CPF", (cab.get(i).getCnpj() != null && !cab.get(i).getCnpj().isEmpty() ? cab.get(i).getCnpj() : cab.get(i).getUnidadeGestora()));
				

				upd.executeUpdate("IF NOT EXISTS (SELECT 1 FROM AD_LICIT WHERE UASG = :UASG AND NUPREGAO = :NUPREGAO) BEGIN INSERT INTO AD_LICIT\r\n"
						+ "(NULICIT, CODPARC, NUPREGAO, SITEPART, SITEPROSP, DTPART, DTVIG, CODUSURESP, CODUSUINC, DTINC, MODAL, CODVEND, OBSERVACAO, LINK, CODUF, DTPROSEDIT, CGC_CPF, UASG)\r\n"
						+ "VALUES(:NULICIT, :CODPARC, :NUPREGAO, :SITEPART, :SITEPROSP, DATEADD(YY, 1, :DTVIG), :DTVIG, :CODUSURESP, 0, GETDATE(), :MODAL, :CODVEND, :OBSERVACAO, :LINK, :CODUF, GETDATE(), :CGC_CPF, :UASG); END");
				upd.setReuseStatements(true);

				insLicitacaoIte(cab.get(i).getItens(), nuLicit);

				System.out.println("Nulicit inserido = " + nuLicit);
				System.out.println();
				}
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);
		}

	}

	public static void insLicitacaoIte(List<Itens> ite, Integer nuLicit) throws SQLException, MGEModelException {

		JapeSession.SessionHandle hnd = null;
		JdbcWrapper jdbc = null;

		try {
			hnd = JapeSession.open();
			jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
			jdbc.openSession();

			NativeSql upd = new NativeSql(jdbc);

			for (int i = 0; i < ite.size(); i++) {

				String concorrencia = DevUtil.getConcorrencia(ite.get(i).getDiferenciado());

				int seq = i + 1;

				upd.setNamedParameter("NULICIT", nuLicit);
				upd.setNamedParameter("SEQUENCIA", seq);
				upd.setNamedParameter("ITEMEDITAL", ite.get(i).getItem());
				upd.setNamedParameter("QTDG", ite.get(i).getQuantidade());
				upd.setNamedParameter("DESCRPRODPARC", DevUtil.removeMarkDown(ite.get(i).getProdutoLicitado()));
				upd.setNamedParameter("CONCORRENCIA", concorrencia);

				upd.executeUpdate(
						"INSERT INTO AD_LICITPROD (NULICIT, SEQUENCIA, ITEMEDITAL,QTDG, DTINC, CODUSUINC, DESCRPRODPARC, CONCORRENCIA)\r\n"
								+ "VALUES(:NULICIT, :SEQUENCIA, :ITEMEDITAL, :QTDG, GETDATE(), 0, :DESCRPRODPARC, :CONCORRENCIA);");

				upd.setReuseStatements(true);
			}

		} catch (Exception e) {
			MGEModelException.throwMe(e);
		} finally {
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);
		}

		System.out.println("Itens inseridos");
	}

	public static void insertDados(DadosParceiro d, List<Endereco> en) throws SQLException, MGEModelException {

		SessionHandle hnd = null;
		JdbcWrapper jdbc = null;

		try {
			hnd = JapeSession.open();
			EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

			jdbc = dwfFacade.getJdbcWrapper();
			jdbc.openSession();

			CallableStatement ct = jdbc.getConnection()
					.prepareCall("{call sankhya.AD_INSERE_NOVOPARCEIRO(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}");
			ct.setQueryTimeout(90);

			if (en.size() > 0) {
				for (Endereco ende : en) {
					ct.setString(1, d.getNomeParc());
					ct.setString(2, d.getRazaoSocial());
					ct.setString(3, d.getCnpj());
					ct.setString(4, d.getDtFundacao());
					ct.setString(5, d.getCep());
					ct.setString(6, d.getNumero());
					ct.setString(7, d.getComplemento());
					ct.setString(8, d.getTelefone());
					ct.setString(9, d.getEmail());
					ct.setString(10, d.getCliente());
					ct.setString(11, d.getTipoPessoa());
					ct.setBigDecimal(12, ende.getCodCid());
					ct.setBigDecimal(13, ende.getCodBairro());
					ct.setBigDecimal(14, ende.getCodEnd());

					ct.execute();
				}
			} else {
				ct.setString(1, d.getNomeParc());
				ct.setString(2, d.getRazaoSocial());
				ct.setString(3, d.getCnpj());
				ct.setString(4, d.getDtFundacao());
				ct.setString(5, null);
				ct.setString(6, d.getNumero());
				ct.setString(7, d.getComplemento());
				ct.setString(8, d.getTelefone());
				ct.setString(9, d.getEmail());
				ct.setString(10, d.getCliente());
				ct.setString(11, d.getTipoPessoa());
				ct.setBigDecimal(12, null);
				ct.setBigDecimal(13, null);
				ct.setBigDecimal(14, null);

				ct.execute();
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JdbcWrapper.closeSession(jdbc);
			JapeSession.close(hnd);
		}

		System.out.println("PARCEIRO INSERIDO COM SUCESSO");
	}

}
