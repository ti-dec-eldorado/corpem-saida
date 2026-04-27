/*    */ package br.com.eldorado.corpem.btn;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ 
/*    */ public class BTASincronizaNotaPedido
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao context) throws Exception {
/* 12 */     Registro[] registros = context.getLinhas();
/* 13 */     for (int i = 0; i < registros.length; i++) {
/* 14 */       Registro linha = registros[i];
/* 15 */       if (linha.getCampo("TIPMOV").toString().equals("P")) {
/* 16 */         FilaDAO.add("PEDIDO", linha.getCampo("NUNOTA").toString(), linha.getCampo("NUNOTA").toString(), "OUT");
/* 17 */       } else if (linha.getCampo("TIPMOV").toString().equals("C")) {
/* 18 */         FilaDAO.add("NF_COMPRA", linha.getCampo("NUNOTA").toString(), linha.getCampo("NUNOTA").toString(), "OUT");
/* 19 */       } else if (linha.getCampo("TIPMOV").toString().equals("V")) {
/* 20 */         FilaDAO.add("NF_VENDA", linha.getCampo("NUNOTA").toString(), linha.getCampo("NUNOTA").toString(), "OUT");
/*    */       } 
/*    */     } 
/* 23 */     context.setMensagemRetorno(String.valueOf(registros.length) + " documentos adicionados na fila de integraÃ§Ã£o!");
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BTASincronizaNotaPedido.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */