/*    */ package br.com.eldorado.corpem.dao;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ public class EstadoDAO
/*    */ {
/* 12 */   static EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/*    */   
/*    */   public static DynamicVO get(BigDecimal codigo) throws Exception {
/* 15 */     PersistentLocalEntity cadastro = dwfEntityFacade.findEntityByPrimaryKey("UnidadeFederativa", codigo);
/* 16 */     EntityVO cadastroEVO = cadastro.getValueObject();
/* 17 */     return (DynamicVO)cadastroEVO;
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\dao\EstadoDAO.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */