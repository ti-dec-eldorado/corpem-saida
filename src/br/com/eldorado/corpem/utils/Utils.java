/*    */ package br.com.eldorado.corpem.utils;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*    */ import br.com.sankhya.jape.sql.NativeSql;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import com.sankhya.util.JdbcUtils;
/*    */ import java.math.BigDecimal;
/*    */ import java.sql.ResultSet;
/*    */ 
/*    */ 
/*    */ public class Utils
/*    */ {
/*    */   public static BigDecimal getSequencia(BigDecimal nunota, BigDecimal sequencia) throws Exception {
/* 15 */     JdbcWrapper jdbc = null;
/* 16 */     BigDecimal retorno = BigDecimal.ZERO;
/* 17 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 18 */     jdbc = dwfEntityFacade.getJdbcWrapper();
/* 19 */     NativeSql sql = null;
/* 20 */     ResultSet rs = null;
/*    */     try {
/* 22 */       sql = new NativeSql(jdbc);
/* 23 */       sql.appendSql("SELECT SEQUENCIAORIG AS RETORNO FROM TGFVAR WHERE NUNOTA =" + nunota + " AND SEQUENCIA = " + sequencia);
/* 24 */       rs = sql.executeQuery();
/* 25 */       if (rs.next()) {
/* 26 */         retorno = rs.getBigDecimal("RETORNO");
/*    */       }
/* 28 */     } catch (Exception e) {
/* 29 */       throw new Exception("SQL Error: " + e.getMessage());
/*    */     } finally {
/* 31 */       JdbcUtils.closeResultSet(rs);
/* 32 */       NativeSql.releaseResources(sql);
/*    */     } 
/* 34 */     return retorno;
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpe\\utils\Utils.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */