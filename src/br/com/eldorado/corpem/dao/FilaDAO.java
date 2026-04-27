/*    */ package br.com.eldorado.corpem.dao;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*    */ import br.com.sankhya.jape.sql.NativeSql;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import com.sankhya.util.JdbcUtils;
/*    */ import java.math.BigDecimal;
/*    */ import java.sql.ResultSet;
/*    */ import java.sql.Timestamp;
/*    */ import java.util.Date;
/*    */ 
/*    */ 
/*    */ public class FilaDAO
/*    */ {
/*    */   public static void add(String tabela, String codigo, String descricao, String tipImp) throws Exception {
/* 20 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 21 */     Date dateobj = new Date();
/* 22 */     DynamicVO filaImp = (DynamicVO)dwfEntityFacade.getDefaultValueObjectInstance("AD_CPMFDI");
/* 23 */     filaImp.setProperty("CADASTRO", tabela);
/* 24 */     filaImp.setProperty("CODIGO", codigo);
/* 25 */     filaImp.setProperty("DESCRICAO", descricao);
/* 26 */     filaImp.setProperty("TIPINT", tipImp);
/* 27 */     filaImp.setProperty("DHALTER", new Timestamp(dateobj.getTime()));
/* 28 */     filaImp.setProperty("STATUS", "P");
/* 29 */     dwfEntityFacade.createEntity("AD_CPMFDI", (EntityVO)filaImp);
/*    */   }
/*    */   
/*    */   public static void update(BigDecimal seq, String status, String log) throws Exception {
/* 33 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 34 */     Date dateobj = new Date();
/* 35 */     PersistentLocalEntity filaImportacao = dwfEntityFacade.findEntityByPrimaryKey("AD_CPMFDI", seq);
/* 36 */     if (filaImportacao == null) {
/* 37 */       throw new Exception("Registro da fila nao encontrado. ID=" + seq);
/*    */     }
/* 39 */     EntityVO filaImportacaoEVO = filaImportacao.getValueObject();
/* 40 */     DynamicVO filaImportacaoVO = (DynamicVO)filaImportacaoEVO;
/* 41 */     String safeLog = (log == null) ? "" : log;
/* 42 */     filaImportacaoVO.setProperty("LOG", safeLog.toCharArray());
/* 43 */     filaImportacaoVO.setProperty("DHALTER", new Timestamp(dateobj.getTime()));
/* 44 */     filaImportacaoVO.setProperty("STATUS", status);
/* 45 */     filaImportacao.setValueObject(filaImportacaoEVO);
/*    */   }
/*    */   
/*    */   public static void updateStatus(BigDecimal nunota, String status) throws Exception {
/* 49 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 50 */     PersistentLocalEntity tgfCab = dwfEntityFacade.findEntityByPrimaryKey("CabecalhoNota", nunota);
/* 51 */     EntityVO tgfCabEVO = tgfCab.getValueObject();
/* 52 */     DynamicVO tgfCabVO = (DynamicVO)tgfCabEVO;
/* 53 */     tgfCabVO.setProperty("AD_STATUSCORP", status);
/* 54 */     tgfCab.setValueObject(tgfCabEVO);
/*    */   }
/*    */   
/*    */   public static void setPayload(BigDecimal seq, String payload) throws Exception {
/* 58 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 59 */     PersistentLocalEntity filaImportacao = dwfEntityFacade.findEntityByPrimaryKey("AD_CPMFDI", seq);
/* 60 */     EntityVO filaImportacaoEVO = filaImportacao.getValueObject();
/* 61 */     DynamicVO filaImportacaoVO = (DynamicVO)filaImportacaoEVO;
/* 62 */     filaImportacaoVO.setProperty("PAYLOAD", payload.toCharArray());
/* 63 */     filaImportacao.setValueObject(filaImportacaoEVO);
/*    */   }
/*    */   
/*    */   public static boolean estaNaFila(String codigo, String tabela) {
/* 67 */     JdbcWrapper jdbc = null;
/* 68 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 69 */     jdbc = dwfEntityFacade.getJdbcWrapper();
/* 70 */     NativeSql sql = null;
/* 71 */     ResultSet rs = null;
/*    */     try {
/* 73 */       sql = new NativeSql(jdbc);
/* 74 */       sql.addParameter(tabela);
/* 75 */       sql.addParameter(codigo);
/* 76 */       sql.appendSql("SELECT 1 FROM AD_CPMFDI WHERE CADASTRO=? AND CODIGO=? AND STATUS='P'");
/* 77 */       rs = sql.executeQuery();
/* 78 */       if (rs.next()) {
/* 79 */         return true;
/*    */       }
/* 81 */     } catch (Exception e1) {
/* 82 */       e1.printStackTrace();
/*    */     } finally {
/* 84 */       JdbcUtils.closeResultSet(rs);
/* 85 */       NativeSql.releaseResources(sql);
/*    */     } 
/* 87 */     return false;
/*    */   }
/*    */   
/*    */   public static void setResponse(BigDecimal seq, String response) throws Exception {
/* 91 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 92 */     PersistentLocalEntity filaImportacao = dwfEntityFacade.findEntityByPrimaryKey("AD_CPMFDI", seq);
/* 93 */     EntityVO filaImportacaoEVO = filaImportacao.getValueObject();
/* 94 */     DynamicVO filaImportacaoVO = (DynamicVO)filaImportacaoEVO;
/* 95 */     filaImportacaoVO.setProperty("RESPONSE", response.toCharArray());
/* 96 */     filaImportacao.setValueObject(filaImportacaoEVO);
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\dao\FilaDAO.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */