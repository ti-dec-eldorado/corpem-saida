/*    */ package br.com.eldorado.corpem.dao;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ 
/*    */ public class CidadeDAO
/*    */ {
/* 13 */   static EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/*    */   
/*    */   public static DynamicVO get(BigDecimal codigo) throws Exception {
/* 16 */     PersistentLocalEntity cadastro = dwfEntityFacade.findEntityByPrimaryKey("Cidade", codigo);
/* 17 */     EntityVO cadastroEVO = cadastro.getValueObject();
/* 18 */     return (DynamicVO)cadastroEVO;
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\dao\CidadeDAO.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */