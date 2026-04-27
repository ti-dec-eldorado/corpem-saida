/*    */ package br.com.eldorado.corpem.btn;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*    */ import br.com.eldorado.corpem.services.NFCompraService;
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ import br.com.sankhya.jape.core.JapeSession;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ 
/*    */ public class GerarJson
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao context) throws Exception {
/* 17 */     JapeSession.SessionHandle hnd = null;
/* 18 */     Registro[] registros = context.getLinhas();
/* 19 */     for (int i = 0; i < registros.length; i++) {
/* 20 */       Registro linha = registros[i];
/*    */       try {
/* 22 */         NFCompraService.send(NotaPedidoDAO.get(new BigDecimal((String)linha.getCampo("CODIGO"))), (BigDecimal)linha.getCampo("ID"));
/* 23 */         FilaDAO.update((BigDecimal)linha.getCampo("ID"), "S", null);
/* 24 */       } catch (Exception e) {
/* 25 */         FilaDAO.update((BigDecimal)linha.getCampo("ID"), "E", e.getMessage());
/* 26 */         FilaDAO.updateStatus(new BigDecimal((String)linha.getCampo("CODIGO")), "E");
/* 27 */         e.printStackTrace();
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\GerarJson.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */