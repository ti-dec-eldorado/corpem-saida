/*    */ package br.com.eldorado.corpem.dao;
/*    */ 
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ 
/*    */ public class ConfiguracaoDAO
/*    */ {
/*    */   public static DynamicVO get() throws Exception {
/* 12 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 13 */     PersistentLocalEntity config = dwfEntityFacade.findEntityByPrimaryKey("AD_CPMCFG", Integer.valueOf(1));
/* 14 */     EntityVO configEVO = config.getValueObject();
/* 15 */     DynamicVO configVO = (DynamicVO)configEVO;
/* 16 */     return configVO;
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\dao\ConfiguracaoDAO.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */