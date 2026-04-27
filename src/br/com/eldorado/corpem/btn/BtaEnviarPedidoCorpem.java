/*    */ package br.com.eldorado.corpem.btn;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*    */ import br.com.eldorado.corpem.services.PedidoService;
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ 
/*    */ public class BtaEnviarPedidoCorpem
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao context) throws Exception {
/* 16 */     Registro[] registros = context.getLinhas();
/* 17 */     Registro linha = registros[0];
/*    */     try {
/* 19 */       PedidoService.send(NotaPedidoDAO.get(new BigDecimal((String)linha.getCampo("CODIGO"))), (BigDecimal)linha.getCampo("ID"));
/* 20 */       FilaDAO.update((BigDecimal)linha.getCampo("ID"), "S", null);
/* 21 */       FilaDAO.updateStatus(new BigDecimal((String)linha.getCampo("CODIGO")), "S");
/* 22 */     } catch (Exception e) {
/* 23 */       FilaDAO.update((BigDecimal)linha.getCampo("ID"), "E", e.getMessage());
/* 24 */       FilaDAO.updateStatus(new BigDecimal((String)linha.getCampo("CODIGO")), "E");
/* 25 */       e.printStackTrace();
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BtaEnviarPedidoCorpem.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */