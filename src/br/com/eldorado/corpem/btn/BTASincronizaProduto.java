/*    */ package br.com.eldorado.corpem.btn;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ 
/*    */ public class BTASincronizaProduto
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao context) throws Exception {
/* 12 */     Registro[] registros = context.getLinhas();
/* 13 */     for (int i = 0; i < registros.length; i++) {
/* 14 */       Registro linha = registros[i];
/* 15 */       FilaDAO.add("TGFPRO", linha.getCampo("CODPROD").toString(), (String)linha.getCampo("DESCRPROD"), "OUT");
/*    */     } 
/* 17 */     context.setMensagemRetorno(String.valueOf(registros.length) + " produtos adicionados na fila de integração!");
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BTASincronizaProduto.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */