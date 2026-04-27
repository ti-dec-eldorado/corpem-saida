/*    */ package br.com.eldorado.corpem.dao;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ public class NotaPedidoDAO
/*    */ {
/* 12 */   static EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/*    */   
/*    */   public static DynamicVO get(BigDecimal codigo) throws Exception {
/* 15 */     PersistentLocalEntity cadastro = dwfEntityFacade.findEntityByPrimaryKey("CabecalhoNota", codigo);
/* 16 */     EntityVO cadastroEVO = cadastro.getValueObject();
/* 17 */     return (DynamicVO)cadastroEVO;
/*    */   }
/*    */   
/*    */   public static void updateStatusSeparacao(BigDecimal codigo, String status) throws Exception {
/* 21 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 22 */     PersistentLocalEntity cabecalhoNota = dwfEntityFacade.findEntityByPrimaryKey("CabecalhoNota", codigo);
/* 23 */     EntityVO cabecalhoNotaEVO = cabecalhoNota.getValueObject();
/* 24 */     DynamicVO cabecalhoNotaVO = (DynamicVO)cabecalhoNotaEVO;
/* 25 */     cabecalhoNotaVO.setProperty("AD_STASEP", status);
/* 26 */     cabecalhoNota.setValueObject(cabecalhoNotaEVO);
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\dao\NotaPedidoDAO.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */